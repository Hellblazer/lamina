# RDR-098 "spread closed", rescored with activity on the line

2026-12-25 (lamina-tj7.13, item 4 of the [recheck list](../../../postmortem/2026-12-25-recheck-list.md)). The rule and expectation were committed first, in [expectation.md](expectation.md). Exploratory: saved end states were read, no circuit was run, and no grade, outcome label or RDR text changed.

## Result

None of the ten settings that carry the label "spread closed" also keeps the line active. All ten are quiet past the line's end from rest, as recorded, and all ten fail the on-line rule on both figures. The label describes a line end that is quiet beside a line that is mostly below threshold too.

The rule asks for V1 activity above 0.2 at cells 6 to 30 on Fig 4, and in the first gap (cells 10 to 13) and every segment on Fig 5. The paper's own curves pass it.

| Setting | Fig 4: smallest value, cells 6 to 30 | Fig 4: line cells above 0.2, of 38 | Fig 5: smallest value, first gap and segment peaks | Fig 5: gap cells above 0.2, of 16 |
| --- | --- | --- | --- | --- |
| Paper's curve | .231 | 28 | .288 | 4 |
| W- x0.15 | .024 | 1 | .053 | 0 |
| W- x0.2 | .127 | 1 | .098 | 0 |
| V1 T+ 1.25, V2 T+ 1.0 | .095 | 18 | .108 | 0 |
| H_V1 0.7, V2 T+ 1.0 | .109 | 17 | .116 | 0 |
| H_V1 0.7, V2 T+ 1.0, symmetrised W | .104 | 18 | .116 | 0 |
| V2 T+ 0.8 | .086 | 14 | .129 | 0 |
| V2 T+ 0.9 | .120 | 18 | .144 | 0 |
| V2 T+ 1.0 | .132 | 20 | .146 | 0 |
| H_V2 0.7 | .099 | 16 | .138 | 0 |
| H_V2 0.8 | .066 | 13 | .099 | 0 |
| Printed model (spreads) | .105 | 1 | .056 | 0 |

Under the looser reading (19 line cells above threshold on Fig 4, any gap cell on Fig 5) V2 T+ 1.0 passes Fig 4 and nothing passes Fig 5.

The same holds for every saved state: of the 174 converged ones with attention on, over the RDR-096, 097 and 098 directories, none passes the strict rule on either figure, whether or not it spreads. In the 78 Fig 5 states no V1 gap cell rises above 0.2. The nearest is V21 = 0, whose smallest first-gap value is .182. So the gap filling that the Fig 5 caption describes has not been seen in V1 in any saved run.

The expectation held.

## Seen afterwards, not part of the rule

- From V2 T+ 1.0 the unbroken line of Fig 4 comes out in five patches of about .3 with stretches of about .14 between them, much like its answer to the five dashes of Fig 5. Its 20 cells above threshold are those patches.
- In V2 the picture is different. H_V2 0.7, H_V2 0.8 and V2 T+ 0.8 pass the strict rule on both figures when it is read on V2 (smallest values .21 to .25). The captions name V1, so this does not count toward the figures.

## A correction to the record

The correction written into `outcome.txt` and the ledger on 2026-12-09 says the captions require the line's cells to fire above threshold. The Fig 4 caption gives no threshold, and the figure itself falls below 0.2 from cell 34. The record also counts gap values of about .10 against W- x0.2. The paper's third and fourth gaps read .09 to .10 as well; only the first gap separates the two. The reading "not found" stands on the rule used here. page_view: Raizada and Grossberg 2001, Figs 4 and 5, pp. 8 and 9.

## Limits

- The required cells were chosen from the paper's curves, and the profiles of three states had been read before the rule was written ([expectation.md](expectation.md) names them).
- The rule reads one threshold crossing per cell. It does not score the shape or the decay of attention along the line.
- The states are those of the settings that were run. This says nothing about settings that were not.

## Files

`rescore.py` reads the states and prints `summary.txt`; `settings.tsv` has the ten settings and the printed model, `states.tsv` all 179 states. It takes a few seconds. Its controls: the paper's curves pass and an all-zero state fails the on-line rule; 57 recorded S1 and S2 pairs are reproduced from the state files; each profile matches the one in its run record.
