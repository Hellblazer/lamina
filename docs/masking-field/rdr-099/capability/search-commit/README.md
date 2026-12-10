# lamina-63u, third round: ART uncommitted nodes on the KG14 chunk field

Seed 5, random W(0) uniform on [0, 2 m_j], alpha 1.0, `Kg14Selection.sizeNormalized()`, the fs7.22 bar unchanged. Code: `match/Commitment`,
`match/CommitParams`, `MatchReset` and `SearchLearner` (commitment optional), `Kg14CapabilitySearch` modes `grid` and `pilot-grid`, run through
`run-search.sh` with `MATCH_KIND=grid|pilot-grid`.

Result: bar not met. The best configurations recognize 80 of 205 (overlap) and 50 of 205 (shape) at 100 passes, which is where bare instar learning
(a7bb947, 80 of 205) already was.

## Equations

All three are engineered (RDR-100). The print has the discrete rule: Carpenter and Grossberg 1987 (ART 1, uncommitted category), Carpenter,
Grossberg and Rosen 1991 (Fuzzy ART: weights start at 1, so |I ^ w_j| = |I| and the match of an uncommitted node is 1; choice
T_j = |I ^ w_j| / (alpha + |w_j|), small alpha favours committed nodes).

1. `dk_J/dt = gamma f(c_J) (1 - k_J)`, `k_J(0) = 0`. f is eq 9 p. 011 (exponent 2, half-maximum .75), the signal that gates eq 12.
2. `m_eff = (1 - k_J) + k_J m`, J the winner the match m of MatchReset is read from.
3. `dc_J/dt += (1/4)(1 - c_J) R B beta k_J S_J`, `S_J = sum_{i in J} x_i Z_i W_iJ`: eq 6's printed bottom-up term (R = 1, B = 3, 4 dc/dt) scaled by `beta k_J`. Applied after each Euler step of eq 6, before the match is read.

No commitment (the option C) is the search as it was: `CommitmentTest.noCommitmentIsTheSearchBitForBit` pins the digest of 70 trials (winner, crossing, end, shut count, match, exact weights) under both match kinds against 3c3580f, taken on a pristine checkout of 11af163.

## Why a template cannot be matched here

ART's commitment assumes the template is the input after one trial. Here one winning trial moves the chunk's weights a few percent of the way to x / sum x
(`one-trial-template-movement.txt`: 1.3 percent at 1 item, 2.5 at 2, 4.3 at 3, 6.3 at 4, mean over the first pass). The total item activity at the end of the trial is .006 for a 2-item list and .013 for a 3-item list (probe traces), and eq 12
relaxes at rate `alpha f(c) sum x`. After the trial that commits a chunk, its template is more than 90 percent the random start. Matching a list against it
tests the list against noise.

## Pilot (3 or 8 passes, seed 5, one thread per configuration, no final score)

`pilot-gamma1/pilot-A.log`, gamma 1 (a winning trial commits the chunk to k about .9): distinct winners 44 to 72 with bias 1 (94 for overlap rho .75 with bias 0, which searched on 5 trials), unique 8 to 28 after 3 passes
(shape rho .5/.75/.9/.97, overlap rho .75/.9). At rho .97 shape, 142 to 153 of 205 trials end with no winner: committed chunks
reject every list and the field runs out of uncommitted ones.

`pilot-gamma0.03/pilot-B.log`, gamma .03 (k charges at about the weights' own rate), 8 passes:

| config | unique | distinct | no-winner trials, last pass |
|---|---|---|---|
| shape .75, bias 0 | 43 | 108 | 0 |
| shape .9, bias 0 | 33 | 84 | 25 |
| shape .75, bias 1 | 16 | 67 | 6 |
| shape .75, bias 3 | 21 | 70 | 4 |
| shape .9, bias 1 | 17 | 67 | 24 |
| shape .5, bias 1 | 17 | 55 | 1 |
| overlap .75, bias 1 | 12 | 45 | 0 |
| overlap .9, bias 1 | 16 | 48 | 17 |

Bias lowered the distinct count at every rho: committed chunks win more lists and the match cannot send them away. The grid took bias 0 and .25, gamma .03, and
dropped overlap rho .9.

## Grid (30 passes, `grid/`)

Six configurations, one thread each, one lab-l run. Recognized is the Wilson 95 percent interval.

| match | rho | bias | recognized | order | noise 20 / 30 | distinct | chunks holding >1 list | no-winner, last pass | committed |
|---|---|---|---|---|---|---|---|---|---|
| shape | .60 | 0 | 54 / 205 = .263 [.208, .328] | .950 | .835 / .712 | 133 | 59 | 0 | 136 |
| shape | .75 | 0 | 60 / 205 = .293 [.235, .358] | .948 | .850 / .733 | 134 | 55 | 1 | 134 |
| shape | .85 | 0 | 31 / 205 = .151 [.109, .207] | .850 | .845 / .742 | 97 | 40 | 17 | 133 |
| shape | .75 | .25 | 21 / 205 = .102 [.068, .152] | .862 | .827 / .722 | 80 | 44 | 5 | 92 |
| shape | .85 | .25 | 23 / 205 = .112 [.076, .163] | .816 | .808 / .775 | 81 | 43 | 25 | 104 |
| overlap | .75 | 0 | 61 / 205 = .298 [.239, .363] | .948 | .830 / .742 | 140 | 57 | 1 | 136 |

Structured field: noise 20 .972, noise 30 .830. No configuration is near the bar (recognized .99 with lower bound .95, order .99, noise within 3 and 5 points).
Shape and overlap tie on recognized (60 and 61); both were taken to a plateau.

## Plateau (`plateau/`, every 5 passes, stop at 3 unchanged checkpoints, at most 100 passes)

Neither stopped on the rule; both ran to 100 passes (churn 11 and 1 lists at the last checkpoint).

| match, rho .75, bias 0, gamma .03 | recognized | order | noise 20 / 30 | distinct | chunks holding >1 list, most on one | committed | no-winner trials, last pass |
|---|---|---|---|---|---|---|---|
| overlap | 80 / 205 = .390 [.326, .459] | .948 | .902 / .812 | 143 | 54, 5 | 148 | 2 |
| shape | 50 / 205 = .244 [.190, .307] | .886 | .848 / .778 | 113 | 48, 8 | 142 | 0 |

Overlap searched on 4 to 9 trials per pass, so it is bare learning with a trivial search; its trajectory repeats a7bb947. Shape peaked at 82 unique and 135 distinct
at pass 40, then fell to 65 and 113 as templates matured and began to reject lists that earlier captured them.

Bar verdict, seed 5: not met on recognized (.39 against .99), order (.95 against .99), noise 20 (.90 against .94 floor), noise 30 (.81, within 5 points of .83: met).
Seed 6 was not run.
