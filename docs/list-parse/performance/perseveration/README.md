# Why the printed LIST PARSE motor repeats the list

2026-12-25 (lamina-tj7.13, item 6 of the [recheck list](../../../postmortem/2026-12-25-recheck-list.md)). The question and expectation were committed first, in [expectation.md](expectation.md). Exploratory: no grade changed.

## Result

The repeat comes from the printed equations and constants. It is not an effect of single precision, of the step or method, or of leftover activity below 1e-6.

- In double precision, at 1/500, 1/1000 and 1/2000 of a unit, the printed motor performs the same items in the same order at every list length from 2 to 7, and it repeats. At 1/500 it agrees with the single-precision record to .002 units.
- Fourth-order Runge-Kutta, the method the paper says it used (A.1, read in the text), gives the same items in the same order at 1/100 and 1/500, with times within .06 units of the finest Euler run.
- Setting plan cells below 1e-6 to zero does not stop the repeat at any length. In the declared run it does not change the order either: a performed item's plan cell never falls that far. Its lowest value is between 3e-6 and 4e-2, and it holds 9e-6 to 4e-2 when its inhibition ends.

The postmortem's doubt was that the negative rests on activity near 1e-8 regrowing, which would depend on the integrator and on floors the paper does not print. The plan cells never get near 1e-8 after a performance, and the paper does name its integrator. RDR-094 had recorded that; the postmortem and the expectation here missed it.

## Where the repeat comes from

Two sources, separated by the arm that removes the leak of the gate (no input to the plan field once G is above .5):

| Arm | What is performed after the first pass (400 units, 1/500) |
| --- | --- |
| Print | The whole list again and again; from five items on, the order breaks down after a few passes. |
| No leak | The first item alone, over and over. At seven items, items 0 and 6. |
| No leak, cut at 1e-6 | The first item alone, except at five items, where the performance stops after one exact pass. |
| Cut at 1e-5 | The first item over and over after a partial repeat; at three items, the first two in turn. |

So the printed gate, which is still open by 4e-4 at G = 1, reloads the later items. The first item needs no leak. The inhibition of return acts only while the item's selection cell is above .5, and that is too short to clear the strongest plan cell: it still holds 4e-4 (two items) to 4e-2 (seven items) at release and grows back by its own feedback.

This agrees with mechanisms 1 and 2 of the [performance record](../README.md), which were found by switching the departures off one at a time. One detail there is wrong for the print: the level "about 8e-8" plays no part.

## Expectation against result

1. The print repeats in double at every step: held.
2. The cut at 1e-6 stops it: wrong. It stops it at no length.
3. Removing the leak alone does not stop it: held in the 400-unit run at every length. In the declared, shorter run the five- and seven-item lists had not repeated yet.
4. Removing the leak and cutting at 1e-6 stops it: wrong, except at five items.

## Limits

- This settles what the printed equations do as read here. The paper says of eq 9 that the selection field "prevents perseveration" by inhibition of return (A.6); on this reading it does not. What the authors' own program did cannot be told from the paper. It prints no initial values for these cells; they start at 0 here.
- The attentional term E of eq 9 is left out, as in the rest of this record.
- The cut is applied after every step, so at 1e-4 it also blocks the loading of the plan field, and what that arm performs depends on the step. It says nothing about the repeat.
- One noise-free list per length.
- At seven items the print leaves out the seventh item in the first pass, as recorded before.

## Files

`run.sh` does everything in about ten seconds: `PrintedMotorProbe` (test tree) writes `runs.tsv` (declared) and `runs-long.tsv` (400 quiet units, added after the first run because five items without the leak had not repeated by the end), `runs-rk4.tsv` holds the Runge-Kutta runs (also added after the first run), and `summarize.py` writes `summary.txt` with the control.
