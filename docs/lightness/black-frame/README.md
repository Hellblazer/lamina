# The black frame on 48 displays

Run 2026-12-25 (lamina-tj7.13, item 7 of the [recheck list](../../postmortem/2026-12-25-recheck-list.md)). Exploratory: it closes nothing and changes no grade. The [expectation](expectation.md) was committed before the run.

The declared test says a black frame changes the black patch by less than 10 percent, on the upper bound of a 95% interval over 12 displays. It was missed by .0007. On 48 displays drawn the same way the average change is the same and the bound falls below the bar.

| Displays | Mean change | 95% interval (Student) | Displays at .1 or more |
| --- | --- | --- | --- |
| seeds 3000 to 3011, the declared test | .0960 | [.0912, .1007] | 2 |
| seeds 3000 to 3047, the same 12 and 36 more | .0962 | [.0936, .0988] | 9 |

The first row reproduces the record, which was the control. Every solve reached the tolerance of 1e-4 (worst residual 9.99e-5). Expectation 4 held.

The declared test had 12 displays and stays a miss. The larger sample says that the average effect at this grid is under 10 percent and that 12 displays were too few to show it. It does not say that each display is under: single displays run from .080 to .126.

The finer grids were not measured. The run at twice and three times the resolution was stopped before it returned any result, because its cost was out of proportion to a miss of .0007 on a bound the paper does not state. Expectations 1 to 3 are untested, and how much of the .096 comes from the grid is still open.

`run.sh base` makes [grid-1.tsv](grid-1.tsv) with `BlackFrameGrid`; `run.sh fine` is the run that was stopped.
