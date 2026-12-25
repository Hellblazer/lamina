# Why the printed LIST PARSE motor repeats the list: expectation

Written 2026-12-25, before the run (lamina-tj7.13, item 6 of the [recheck list](../../../postmortem/2026-12-25-recheck-list.md)). Exploratory: it closes nothing and changes no grade.

## Question

The printed motor performs the list and then starts again, in 300 of 300 lists. That is on record. The explanation is not settled. The performance README says a performed item's plan cell regrows from about 8e-8, fed by the leak of the printed gate, 1 - f4(G) = 4e-4 at G = 1. The postmortem answers that activity this small depends on the integrator and on floors the paper does not print, and proposed a test: double precision, half the step, plan cells cut to zero below 1e-6. "If perseveration stops, it is residual activity, not print."

## Run

Equations 2, 3 and 9 to 21 in double (the motor is `MotorEquations`), printed constants, chunks inert, no noise, one list per length 2 to 7 (without noise the outcome does not depend on which items are used). The protocol is the harness's: cue at 5L + 5, then 12L + 40 units. An item counts as performed when T rises past .45.

Arms: the print; the cut at 1e-8, 1e-7, 1e-6, 1e-5 and 1e-4 after every step; the leak removed (no input to the plan field once G is above .5); both. Each at steps of 1/500, 1/1000 and 1/2000. The run also records how low each performed item's plan cell goes, and what it holds when its inhibition ends (S back at .5).

Control: the print in double must give the recorded performance times to within .02 units and the recorded order, at every length.

## How to read the cut

The cut does two things. It removes a residue below the level, and it also blocks the leak, a term the paper prints, because one step of leak adds less than the cut. How much it blocks depends on the step. So a stop under the cut alone does not show that the equations stop. It shows that the repeat grows from activity below that level. The arm without the leak separates the two sources.

## Expectation

1. The print repeats the list in double at every step size. Precision and step are not the cause.
2. The cut at 1e-6 stops the repeat at every length.
3. Removing the leak alone does not stop it: the earlier record repeats 300 of 300 with a gate that closes to about 1e-14, although at another floor and rate decay.
4. Removing the leak and cutting at 1e-6 stops it.

If 1 fails, the recorded negative is a numerical artefact. If 1 and 2 hold, the printed equations do repeat, from activity far below anything the paper discusses, and whether the authors' own simulation did cannot be told from the paper.
