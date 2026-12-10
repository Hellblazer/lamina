# lamina-63u, fourth round: fast commit, slow recode

Seed 5, random W(0) uniform on [0, 2 m_j], alpha 1.0, `Kg14Selection.sizeNormalized()`, the fs7.22 bar unchanged. Code: `match/CommitParams` (new
component `fast`, A), `Commitment.learn`, `SearchLearner` (calls it each step); `Kg14CapabilitySearch` modes `one-trial`, `grid`, `pilot-grid`, run through
`run-search.sh`. The kit's `InstarLaw` is untouched. A = 0 is the third round's search bit for bit (`FastCommitTest.fastGainOffIsTheCommitmentSearchBitForBit`,
digests taken on 6dea6d7).

Result: bar not met. The first winning trial now writes the list into the template (99 to 100 percent of the way for an uncommitted winner, committed
chunks' weights sum to 1.000), and capture stays: best grid cell 55 of 205 recognized, plateau 61 of 205 (.298, Wilson [.239, .363]), against .99.

## Equations

The print has the discrete rule (Carpenter, Grossberg and Rosen 1991 Fuzzy ART: an uncommitted node learns at rate 1, so its first trial writes the input,
and a committed node recodes at beta < 1). Both lines below are engineered, an RDR-100 departure.

1. Commitment, unchanged from the third round (engineered): `dk_J/dt = gamma f(c_J) (1 - k_J)`, `k_J(0) = 0`, f eq 9 p. 011. Here gamma 1 and the bias
   beta 0 (no extra bottom-up gain for committed chunks).
2. The instar rate gated by commitment (engineered): eq 12's `alpha` becomes `alpha (1 + A (1 - k_J))`, applied as a second law on the same weights after each step
   of eq 12 (Lie splitting, as the reset's inhibition is). With `X = sum_i x_i` the bracket of eq 12 is `x_i (1 - W_iJ) - W_iJ (X - x_i) = X (x_i / X - W_iJ)`, so the extra
   term relaxes W_J to `x / X` and is taken as the exact relaxation over the step (stable at any A):
   `W_iJ <- x_i/X + (W_iJ - x_i/X) exp(-dt alpha A (1 - k_J) f(c_J) X)`.

One-trial movement, closed form. With x and c constant and k charging by equation 1, the fraction of the way to `x / X` after time t is
`1 - exp(-alpha X A (1 - exp(-gamma f t)) / gamma)` for the fast term alone (the slow law adds `alpha X f t`, a few percent). At X = .0058 (the total item activity
at the end of a 2-item list's trial), f(1) = .64, five time units, gamma 1: A = 100 gives .43, A = 300 .81, A = 1000 .996. `FastCommitTest` pins the closed form (k held at 0,
.5 and 1; k charging) and that the same numbers give .995 and .43. A = 1000 is the smallest round number that puts the smallest list (size 1, the smallest X) past .99.

## One-trial check (`one-trial-movement.txt`, first pass of 205 trials, random start, rho 0, gamma 1, no search)

Fraction of the way to x / sum x of the trial's winner, `1 - |W1 - t| / |W0 - t|`, over the winner's taps, x at the trial's end. "Uncommitted" is the winners whose
k was below .05 before the trial (the others are chunks that an earlier list already committed, which learn at the slow rate and should not move).

| A | size 1 | size 2 | size 3 | size 4 | uncommitted winners, worst of all |
|---|---|---|---|---|---|
| 0 | .0135 | .0293 | .0473 | .0674 | .0130 |
| 100 | .417 | .688 | .849 | .934 | .414 |
| 300 | .797 | .968 | .996 | 1.000 | .794 |
| 500 | .929 | .997 | 1.000 | 1.000 | .927 |
| 1000 | .995 | 1.000 | 1.000 | 1.000 | .995 |

(Uncommitted winners at A = 1000: 5, 19, 46 and 46 of the trials at sizes 1 to 4.) The winner's k after the trial is .90 (size 1) to .96 (size 4) at gamma 1: the existing
commitment ODE commits the chunk by the time the template is written, so no change to it was needed. Not every winner is uncommitted: at size 4, 74 of 120 first-pass trials
are won by a chunk an earlier list had committed, which is capture already in the first pass. Other chunks moved by more than 1e-3 of their weight sum: 2.4 to 2.7 per trial at
sizes 1 to 3 (partial writes on chunks that were active at a low f), about 1 at size 4.

## Grid (30 passes, `grid/`; one lab-m run, one thread per configuration)

gamma 1, bias 0, A 1000, maxTime 60. Structured field: recognized 205/205, noise 20 .972, noise 30 .830. Wilson 95 percent intervals.

| match | rho | recognized | order | noise 20 / 30 | distinct | chunks holding >1 list (most on one) | committed | no-winner, last pass |
|---|---|---|---|---|---|---|---|---|
| shape | .75 | 55 / 205 = .268 [.212, .333] | .874 | .903 / .805 | 103 | 40 (14) | 148 | 0 |
| shape | .90 | 11 / 205 = .054 [.030, .094] | .762 | .928 / .898 | 49 | 32 (16) | 142 | 33 |
| shape | .97 | 6 / 205 = .029 [.014, .062] | .832 | .895 / .848 | 51 | 43 (12) | 153 | 71 |
| overlap | .90 | 18 / 205 = .088 [.056, .135] | .782 | .898 / .865 | 58 | 38 (17) | 136 | 3 |
| overlap | .97 | 14 / 205 = .068 [.041, .111] | .762 | .942 / .863 | 57 | 39 (12) | 138 | 18 |
| overlap | .985 | 18 / 205 = .088 [.056, .135] | .792 | .910 / .843 | 64 | 42 (9) | 146 | 45 |

The third round's best grid cell was 60 of 205 (shape .75, slow commit), so the fast commit moved nothing at rho .75 and made higher vigilance worse.

## Plateau (`plateau/`, shape rho .75, every 5 passes, quiet 3, at most 100)

Ran to 100 passes (churn 10 at the last checkpoint).

| | recognized | order | noise 20 / 30 | distinct | chunks holding >1 list (most) | committed | no-winner, last pass |
|---|---|---|---|---|---|---|---|
| shape .75, A 1000 | 61 / 205 = .298 [.239, .363] | .896 [.866, .920] | .920 / .808 | 109 | 37 (12) | 162 | 0 |

Unique rose from 50 (pass 5) to 72 (pass 100), distinct from 93 to 109. Seed 6 was not run (seed 5 fails).

## Bar verdict, seed 5: not met

Recognized .298 against .99 (Wilson lower .239 against .95); order .896 against .99; noise 20 .920 against the .94 floor (.972 - .03); noise 30 .808, within 5 points of .830 (met).

## Why, from the counts

The mechanism worked as built; it was not the limit. Counts (`diagnostic/capture-6-passes.txt`, a separate 6-pass run of the same configuration, source in `Diag.java.txt`):

- 140 chunks are committed and their weights sum to 1.000 (range .997 to 1.003): each holds a written template. Lists land on 92 distinct chunks of 205; the six largest captures, all size-4 chunks, hold 6 to 13 lists each
  in the search-free readout; 161 of 205 lists are won by a chunk of their own item set (the capture is among orders of one set, not across sets).
- The 65 chunks that never committed have weight sums of .63 on average (range .13 to 1.12); their random start sums averaged .618, against 1.177 for the chunks that later committed.
  So which chunks win is set by the random draw of the start strength, and the chunks that never won are weaker than every written chunk of their set.
- During learning, rho .75 lets a wrong-order template through (only 30 to 37 trials per pass search at all). At rho .9 and up the search shuts 2 to 4 chunks per searched trial and ends
  with no winner on 33 to 71 trials at the 60 time unit horizon; a 240 horizon cut no-winner at rho .9 from 38 to 2 in a 5-pass pilot and left distinct at 44, so search time is not the limit.
  Higher vigilance gave fewer distinct chunks, not more (grid table).

Reading of these counts (a hypothesis, not tested): a template written fast is a sum-1, nearly flat pattern, so the drive it gives a list of its item set differs between orders by a few percent, and the
search-free readout goes to the chunk with the largest drive. The strong committed chunks therefore win every order of their set in the readout, whatever the search did to the weak ones in training.

The follow-up this points at, not run: the uncommitted chunk's bottom-up drive. ART's uncommitted node has all weights 1, the largest drive in the field, and is chosen only when the committed
nodes fail the match; here an uncommitted chunk has a random weight sum between .13 and 1.2 and no gain of its own, so its place in the competition is set by the draw. A drive for
the uncommitted chunk of its own (the template sum held at 1 for k = 0, or a gain `1 + B (1 - k)` on its bottom-up input) is the analogue the print has; the bar condition (random W(0)) is unchanged by it.
This is a hypothesis from the counts above, not a result.
