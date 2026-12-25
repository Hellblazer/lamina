# RDR-098 "spread closed", rescored with activity on the line: rule and expectation

Written 2026-12-25, before the scoring (lamina-tj7.13, item 4 of the [recheck list](../../../postmortem/2026-12-25-recheck-list.md)). Exploratory: it reads saved end states, runs no circuit, closes nothing and changes no grade, outcome label or RDR text.

## Question

RDR-098 calls the spread closed when layer 2/3 z at cells 47 to 51 is at or below the output threshold 0.2 in V1 and V2. A line that is silent everywhere meets that. Ten settings carry the label from rest. Do any of them also hold activity on the line?

## What the figures show

page_view: Raizada and Grossberg 2001, Figs 4 and 5 and their captions, pp. 8 and 9; the curves are the digitised ones in `gates/fig4c.txt` and `gates/fig5c.txt`.

- Fig 4c is above 0.2 at cells 4 to 33 and below it from cell 34 to the end of the line at cell 43. A rule asking for every line cell above threshold would fail the paper's own curve. The Fig 4 caption states no threshold for the line.
- The Fig 5 caption says regions of above-threshold activity form between the segments. In Fig 5c only the first gap (cells 10 to 13) is above 0.2 throughout. The second gap reads .15 to .20, the third and fourth .09 to .10.

## Rule

The quantity is the V1 readout the captions name: rectified z of the horizontal plane, mean of the line's two rows. The threshold is 0.2, met strictly above.

- Past the end, on each figure: S1 and S2 as RDR-098 defines them, unchanged.
- On the line, Fig 4: every cell from 6 to 30 above 0.2.
- On the line, Fig 5: every cell of the first gap, 10 to 13, above 0.2, and at least one cell above 0.2 in each of the five segments.
- A looser reading is reported beside it: Fig 4, at least 19 of the 38 line cells above 0.2; Fig 5, at least one gap cell anywhere above 0.2.

A setting closes the spread with the line active when both parts hold on both figures from rest. The smallest value over the required cells is reported, so a near miss shows as one.

Controls. The paper's two curves must pass the on-line part. An all-zero state must pass the past-end part and fail the on-line part. The peak recomputed from each state file must equal the S1 and S2 values already recorded for the ten settings and the printed model.

Scope. The ten settings and the printed model first, then every other converged Fig 4 and Fig 5 state with attention on in the RDR-096, 097 and 098 directories, probe starts included.

## What had been seen

The Fig 4 and Fig 5 readouts of W- x0.2, the printed model and V21 = 0 are printed in `outcome.txt` and were read before this rule was written, and so was the start of the Fig 4 readout of V1 T+ 1.25. For those the result is known, not predicted: W- x0.2 fails both figures. The cells 6 to 30 and 10 to 13 were chosen from the paper's curves.

## Expectation

None of the ten settings passes on either figure under the strict rule, and none passes on both under the looser one. Among all saved states none passes both parts on both figures. The expectation is wrong if any setting does.
