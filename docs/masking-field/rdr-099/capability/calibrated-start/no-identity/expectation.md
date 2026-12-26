# Learning without the teacher's identity signal: expectation

Written 2026-12-26, before the run (lamina-tj7.13, item 9 of the [recheck list](../../../../../postmortem/2026-12-25-recheck-list.md)). Exploratory: it closes nothing and changes no grade.

## Question

RDR-099's learner gives each of 205 lists its own chunk, on three seeds. A teacher names the list on each trial, and a chunk that already holds another list is reset. Does the result survive without the name?

## Run

The passing learner (arm `resetfastwm`) from the same calibrated starts, seeds 5, 6 and 7, at the printed learning rate and at 1.0, with the fast-commit rate held at 1000. In the arm without the signal every list is presented under the same name, so no chunk is ever mismatched and the reset never fires. A chunk is still marked committed once it has won a trial, which needs no name. Everything else stays: the eligibility rule read from working memory, fast commit, the order of presentation, and stopping after three passes without a change (at most 40).

Beside it: the same code with the signal on, the calibrated start before learning, and the structured field.

Controls: with the signal the count must be 205 of 205 on each seed, as recorded; the start on seed 5 must be 39; the arm without the signal must report 0 resets.

Two other aids stay in both arms and are not tested: which items a chunk may learn is wired in and enforced by the eligibility rule, and the end of the presentation is given.

## How to read it

The bar is RDR-099's: at least .99 recognized with a Wilson lower bound of at least .95. Met on all three seeds without the signal: the name was not needed, given the eligibility rule. Missed: the 205 of 205 belongs to the supervised learner only, and the count is reported beside the start's.

## Expectation

1. Without the signal the bar is missed on every seed, at both rates.
2. The count is still well above the start: between 80 and 180 of 205.
3. The misses are among lists of three and four items, where one item set has 6 or 24 orders: a committed chunk wins further orders of its own items.
4. The printed rate does at least as well as 1.0, because a committed chunk that wins another order is overwritten less.
