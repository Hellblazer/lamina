# The black frame at a finer grid: expectation

Written 2026-12-25, before the run (lamina-tj7.13, item 7 of the [recheck list](../../postmortem/2026-12-25-recheck-list.md)). Exploratory: it closes nothing and changes no grade.

## Question

The declared test says a black frame changes the black patch by less than 10 percent, on the upper bound of a 95% interval over 12 displays. The recorded value is .0960 [.0912, .1007]: a miss by .0007. An earlier audit ran two of the displays (seeds 3001 and 3004) at twice the resolution, on a solver since replaced, and found the change lower by .0021 and .0027. The record calls the verdict undecided. Does the miss survive a finer grid?

## Run

The full model with the paper's constants, seeds 3000 to 3011, each display without a frame and with the black frame, scored as in `LightnessCapability` (absolute change of the black patch over its value without the frame, Student interval).

Refinement by a factor r: each pixel becomes r x r pixels, every radius and Gaussian width (eps_H, eps_E, alpha, zeta_A, eps_A) is multiplied by r, and the horizontal-cell coupling is divided by r squared, since the number of neighbours grows by about that much. Nothing else changes.

- r = 1 and r = 2 on all 12 displays.
- r = 3 on seeds 3000, 3001 and 3004, to see whether the change settles.
- r = 1 on 48 displays (seeds 3000 to 3047), to see how much of the miss is the sample of 12.

Control: r = 1 on the 12 displays must give .0960 [.0912, .1007]. Every solve must reach the harness tolerance of 1e-4.

## How to read it

The model of the paper is defined on pixels, so the declared test at 200 x 200 stays a miss whatever happens here. If the upper bound at r = 2 is below .1, the miss belongs to the grid and says nothing about the equations. If it is .1 or more, the miss stands at both grids.

## Expectation

1. At r = 2 every display's change is lower than at r = 1, by .001 to .004.
2. The interval at r = 2 is about [.089, .099], so the bound holds there.
3. From r = 2 to r = 3 the change moves by less than from r = 1 to r = 2.
4. With 48 displays at r = 1 the mean stays between .093 and .099, and the narrower interval ends below .1.
