# lamina-fs7.22: does the KG14 field recognize better after learning

Field `Kg14Fixture.field(seed, 5)`, CHOSEN gains, printed laws, `Kg14LearningProtocol` (compensated, dt 2^-8, 205 lists, 90,200 trials in
440 passes). Harness: `Kg14Capability` (all four measures, one code path for before and after), `Kg14CapabilityStates` (analytic
states, sampling, the confirmation run), tests `Kg14CapabilityTest` (11) and `Kg14CapabilityStatesTest` (7). Run with
`run-capability.sh` under `lab-remote`. The bead's text is the spec; Amendment 1 (margin read at the trial end) is applied and the old
reading is printed beside it.

This README covers the first test only. Every later round and its score is indexed at the end (Rounds after the first test); the RDR-099 outcome section carries the full account.

## Tests in plain words

- Exact pick (1): for each of the 205 lists, the field picks the chunk that codes that list.
- Margin (2): how far the picked chunk's activity stands above the best other chunk at the end of the trial (median and minimum over the 205 lists).
- Order (3): for each list of two or more items, the chunk for its own order is above the chunk for each other order of the same items.
- Noise (4): the share of trials that still pick the right chunk when each pulse of a list is scaled at random by up to 10, 20 or 30 percent.
- E1 and E1c (diagnostics): the number of chunks whose d_j is below 1 (E1) and at most .1 (E1c). d_j is the fraction of the distance from a chunk's starting weights to its target that is still left.
- The bar: the capability rule met when exact pick is no worse and at least two of margin, order and noise are better (the declared rules below).

## Result

The bar is not met on seed 5, at the printed rate or at any learned state tried. Naive weights (W(0), the weights before learning) already score perfectly on the exact
pick and on order sensitivity, so those two cannot improve, and the margin and the noise fraction do not move by more than their sampling
error. Learning itself works as described (d_j, the fraction of the distance to target still left, falls as the closed form says, every trial is won by its own chunk, N3 7.7e-4); it just does not buy
recognition on these measures, because W(0) already recognizes.

## Definitions

Chunk j codes list `orders[j]`; the correct pick for list j is chunk j. A field is frozen weights read by a `Kg14Circuit` with no law, batch
of every chunk, through `Kg14Readout.select` (first step with some c above .2). Before learning the field is `float(W(0))`; after, the
learner's `float(hi - lo)` (`Kg14Capability.frozen`, tested equal to `Learner.frozenDescription`).

1. Exact pick: lists whose winner is their own chunk, of 205.
2. Margin, Amendment 1: c of the picked chunk minus the best other c at the trial's end (crossing + 1,280 steps); median and minimum over the 205 lists.
   The old reading (at the crossing) is printed too. `Kg14Capability.readEnd` keeps stepping past the crossings; its crossings equal `select`'s (checked on every list) and its end
   c equals a learning trial's end c (tested).
3. Order: each list of two or more items against each other order of the same items (3,080 pairs); own-order chunk's c strictly above the permuted-order chunk's at the
   crossing readout. A tie is not a win.
4. Noise: every pulse of a list scaled by `1 + level u`, u uniform on [-1, 1], independent per pulse, level 10, 20, 30 percent. The bead does not say per pulse or per step;
   per step averages away inside a 192-step pulse. The draws depend on seed, level, draw and list only, so both sides meet the same draws.

Declared rules (the bead states the bar, not these): exact no worse = after at least before; margin better = median up and minimum not down; order better = fraction up; noise better =
mean over the three levels up and no level down; capability met = exact no worse and at least two of margin, order, noise better. For the sampled states: better only if the 95 percent intervals do not overlap.

## Step 2: W(0), seeds 5 to 9 (`before-w0/`, full enumeration, 20 draws per list and level)

| seed | exact | order | noise 10% | noise 20% | noise 30% | margin at crossing, median / min |
|---|---|---|---|---|---|---|
| 5 | 205/205 | 3080/3080 | 4100/4100 | .9788 | .8449 | .207125 / .207118 |
| 6 | 205/205 | 3080/3080 | 4100/4100 | .9724 | .8183 | .210785 / .210779 |
| 7 | 205/205 | 3080/3080 | 4100/4100 | .9802 | .8473 | .225137 / .209508 |
| 8 | 205/205 | 3080/3080 | 4100/4100 | .9766 | .8539 | .192999 / .192986 |
| 9 | 205/205 | 3080/3080 | 4100/4100 | .9683 | .8163 | .207544 / .207531 |

No headroom on exact pick, order, or noise at 10 percent: naive is perfect. The probe's own picks at W(0) (`probe_printed_trial0_seed*.json.gz`) agree, 205 of 205 on every seed.
Noise at 20 and 30 percent has room. The end-of-trial margin for seed 6 is in `before-w0/before-seed6-new-format-from-stopped-span.txt` (7.0718 / 1.8840); seeds 7 to 9 were not measured under Amendment 1.

## Seed 5, 440 passes at the printed rate (`seed5-printed-rate/`)

| measure | W(0) | after 440 passes |
|---|---|---|
| exact pick | 205/205 | 205/205 |
| margin, trial end, median / min | 7.069001 / 1.883767 | 7.069806 / 1.883871 |
| margin, crossing (old rule), median / min | .207125 / .207118 | .212942 / .212931 |
| order | 3080/3080 | 3080/3080 |
| noise 10% | 4100/4100 | 4100/4100 |
| noise 20% | 4013/4100 = .9788 | 4012/4100 = .9785 |
| noise 30% | 3464/4100 = .8449 | 3464/4100 = .8449 |

Margin by list size at the trial end (`lists-margins-*-seed5.tsv`, one value per size, every list of a size gives the same number to 4 digits):

| items | 1 | 2 | 3 | 4 |
|---|---|---|---|---|
| before | 1.8838 | 3.8207 | 5.5900 | 7.0690 |
| after 440 | 1.8839 | 3.8195 | 5.5908 | 7.0698 |

The trial-end margin is the winner's saturation level, set by the chunk's size, not by its weights. Its changes under learning are 1e-4 relative, a rise at the printed rate
and a fall in the analytic states below. By the declared rule the margin counts as better here (median up, minimum up), exact is no worse, order and noise are not better:
one of three, **bar not met**. The old reading also moves up (.207 to .213) but that is the crossing step shifting; it is not a recognition signal.

d_j: median .96977, max .98708, E1c (d_j <= .1) 0 of 200, E1 (d_j < 1) 200 of 200, no rise between checkpoints. N3 7.747e-4. All 90,200 learning trials won by their own chunk.
Exact picks stay 205 at all 23 checkpoints (`span-seed5.txt`, trajectory). The pass files (about 660 MB) are not kept; the manifest and the 23 checkpoints are in `records/`.

## Analytic learned states, seed 5 (`states/states-seed5.txt`)

State: `W_j = T_j + (W_j(0) - T_j) d` over every multi-item chunk's taps, T_j the probe's target. Order: 500 of 3,080 pairs, noise: 600 presentations per level, Wilson
95 percent; margin: all 205 lists, median with a bootstrap interval over lists (degenerate, because the median is the size-class value), and the minimum. Same pairs, lists and amplitudes for every state.

| d | exact | margin end median | margin end min | order | noise 10% | noise 20% | noise 30% | bar |
|---|---|---|---|---|---|---|---|---|
| W(0) | 205 | 7.0690 | 1.8838 | 1.000 [.992, 1] | 1.000 [.994, 1] | .972 [.955, .982] | .830 [.798, .858] | |
| .50 | 205 | 7.0679 | 1.8837 | 1.000 [.992, 1] | 1.000 [.994, 1] | .972 [.955, .982] | .830 [.798, .858] | not met |
| .20 | 205 | 7.0671 | 1.8830 | 1.000 [.992, 1] | 1.000 [.994, 1] | .968 [.951, .980] | .828 [.796, .856] | not met |
| .10 | 205 | 7.0676 | 1.8831 | 1.000 [.992, 1] | 1.000 [.994, 1] | .968 [.951, .980] | .828 [.796, .856] | not met |
| .03 | 205 | 7.0673 | 1.8829 | 1.000 [.992, 1] | 1.000 [.994, 1] | .968 [.951, .980] | .827 [.794, .855] | not met |
| .01 | 205 | 7.0675 | 1.8831 | 1.000 [.992, 1] | 1.000 [.994, 1] | .968 [.951, .980] | .827 [.794, .855] | not met |

Every capability's interval at every d overlaps W(0)'s except the margin median, whose interval is a point and reads "worse" by .001 to .002 (.02 percent) with the minimum down by about .0005.
Nothing is better at any d. Order is at its ceiling; the noise fractions are flat or down by one or two presentations.

## Confirmation run (`confirm-alpha-0.825/`)

Alpha .825 (825 times the printed rate; the departure from the print is parameterised, default .001), 40 passes, chosen so the median chunk reaches d = .1: alpha = .001 x ln(10) / (40 x gamma_median), gamma_median = 6.979e-5 from the probe.
Nothing looked best among the states, so d = .1 (the E1c threshold) was the one confirmed.

| | real, 40 passes | analytic, per-chunk gamma | analytic, uniform d = .10046 |
|---|---|---|---|
| d_j median / max | .10046 / .37657 | .09994 / .37711 | |
| exact | 205 | 205 | 205 |
| margin end median / min | 7.0671 / 1.8836 | 7.0674 / 1.8835 | 7.0676 / 1.8831 |
| order | 500/500 | 500/500 | 500/500 |
| noise 10 / 20 / 30% | 600 / 581 / 497 | 600 / 581 / 497 | 600 / 581 / 497 |

Worst |real d_j - predicted| 1.0e-3 (chunk 80). The 2-item chunks learn slower (gamma 2.96e-5), so d_j is not uniform: .10 for 4-item chunks, up to .377 for 2-item, in both the run and the prediction;
E1c (all d_j <= .1) is 0 of 200 in this run for that reason. N3 7.877e-4, every one of the 8,200 trials won by its own chunk. The shortcut holds: the real run and the analytic states agree within the intervals on every capability,
the noise counts are identical, and the margin differs at the 4th digit.

## What the numbers say about the bar

- Exact pick (1) and order (3) are at their ceilings before learning, so the bar needs margin (2) and noise (4) to improve. Noise at 20 and 30 percent has room (about 3 and 16 percent short) and does not move.
- The trial-end margin is a function of list size and of the circuit's gains, and varies by about 1e-4 relative with learning. The bar's wording "better" is decided by the fifth digit there.
- At the printed rate 440 passes close 3 percent of the distance to T_j. Reaching d = .01 in the analytic state, about 30 times as far, still gives no gain on any measure.

## Notes

- Seeds 6 to 9 were not run after learning: the owner stopped them. Seed 6's span was cut at the start of its learning run and its lab-remote process ended; nothing was left running on chas. Seed 6 to 9 W(0) rows above are complete.
- Seeds 5 to 9 W(0) were first measured before the end-of-trial margin and supplement lines existed (`before-w0/`); the seed 5 span run and `margins-seed5.txt` reproduce the same numbers.
- The seed 5 span ran on the tree at 91188e0. The sampled states and the confirmation ran from a copy of 91188e0 plus the harness and the rate parameter only, so another session's uncommitted edits to the main sources did not enter.
- Learning rate: `Kg14Circuit(d, batch, Precision, float alpha)`, `Kg14LearningProtocol.Learner(d, precision, dt, alpha)` and `Kg14LearningProtocol.run(..., alpha)`; default `Kg14Params.LEARNING_RATE` = .001. A rate other than the printed one is an engineering departure (RDR-100); the manifest records `learningRate`.

## Rounds after the first test

The first test found W(0) already recognizing 205 of 205, so the bar could not be met. Later rounds start from a field that does not recognize and score the learned weights frozen, with no teacher and no search. Seed 5, recognized lists of 205, one commit each; the account, the departures from print and the scope are in the RDR-099 outcome section.

| round | directory | commit | score |
|---|---|---|---|
| random start, instar alpha 1.0, plain | `random-start/` | a7bb947 | 80 (5 before learning) |
| overlap match and reset | `search/` | 3841212 | 62 |
| shape match and reset | `search-shape/` | 3c3580f | 9 to 18 |
| commitment state | `search-commit/` | 6dea6d7 | overlap 80, shape 50 |
| fast commit, A = 1000 | `search-fastcommit/` | 2dcbc0e | 61 |
| fixed point of eq 12, teacher-forced (diagnostic, not learning) | `fixed-point/` | 6cd1987 | 205 |
| identity reset, random start | `search-teacher/` | a57a28b | 10 |
| calibrated start, plain | `calibrated-start/` | 1c50cc3 | 48 (start 39) |
| calibrated start, identity reset | `calibrated-start/` | 1c50cc3 | 120 |
| calibrated start, reset plus fast commit | `calibrated-start/reset-fast/` | a39d644 | 114 |
| per-chunk captor diagnostic | `calibrated-start/diagnostic/` | 68445cc | not a score: 7 of 201 tagged chunks hold a shorter list than their size |
| item-set eligibility, teacher's key | `calibrated-start/eligibility/` | 68445cc | 205 on seeds 5, 6, 7 |
| item-set eligibility, read from working memory | `calibrated-start/eligibility-wm/` | f141f78 | 205 on seeds 5, 6, 7 |

Why the overlap and shape rounds fail. On the structured field with no learning (`search-shape/separation-seed5.txt`), the worst own-list score of a structured template exceeds the best score of any other order of the same items at every size, but by little: overlap match at size 2 is .969 against .896, at size 3 .962 against .926, at size 4 .987 against .976, a window of about .01 at size 4. Raising rho trades capture for no-winner trials: at rho .75 the overlap match captures lists that share chunks (53 chunks hold more than one list), and at rho .90 more trials find no winner. Neither setting separates the orders of a list, and a trial with no winner learns nothing. The shape (correlation) match at rho .96 to .98 recognizes 9 to 18 of 205 with the same shortfall. The stated size-4 window is a reading of these separation numbers, not a separate run.
