# LIST PARSE masking field: selectivity on subset and sequence fields

Date: 2026-12-05. Follows `listparse-2008-port.md`. Test: `ListParseSelectivityTest`.

## Prediction and result

Prediction, recorded before the run: with uniform W = .001 the field selects by item set and not by
order, because permutations of one set get identical input. Falsifier: a winner of the wrong size or
the wrong set.

Falsified for set selectivity. The field picks the right set only when the list has N >= n-1 items
(n = alphabet size). For N <= n-2 a longer chunk that contains the list wins, every time. Order
selectivity is absent, as predicted, but for a different reason than a tie: see P4.

## Protocol

LIST PARSE circuit at its defaults (b = .7, e = .05, F = 1.25), dt = 5e-5, self-rate check on
(max rate*dt < 1.5). Items are .1 for 1 time unit, 5 apart. Read at the end of the last item's
window (t = 5N) and again 5 later. Winner = largest C, must be positive. No parameter was tuned.

Runner: lists that share a prefix share the integration up to that prefix, so the 64 (325) lists of
a field cost one tree walk, with the state copied at each node. The state at t = 5N for a list is
exactly the state of every longer list that begins with it.

## Results

Set-correct = the winner's item set equals the list's set. "Held" = the same winner at +5.

| Experiment | Field | W | N=1 | N=2 | N=3 | N=4 | N=5 | Positive | Max rate*dt | Winner C | Run |
|---|---|---|---|---|---|---|---|---|---|---|---|
| S4 | 15 subsets | .001 | 0/4 | 0/12 | 24/24 | 24/24 | | all, held all | .679 | 8.1e-8..1.1e-7 | 0.6 s |
| P4 | 64 sequences | .001 | 0/4 | 0/12 | 24/24 | 24/24 | | all; held 4, 10, 24, 24 | .205 | 9.2e-8..1.8e-7 | 6.2 s |
| P4-learned | 64 sequences | eq 6 fixed point | 4/4 | 0/12 | 0/24 | 0/24 | | all; held all | 1.223 | .16..0.25 | 6.0 s |
| S5 (held out) | 31 subsets | .001 | 0/5 | 0/20 | 0/60 | 120/120 | 120/120 | all, held all | .563 | 9.6e-8..1.4e-7 | 7.8 s |
| P5-learned (held out) | 325 sequences | eq 6 fixed point | 5/5 | 0/20 | 0/60 | 0/120 | 0/120 | all; held 5, 20, 60, 0, 120 | .092 | .21..0.28 | 734 s on chas lab-l |

Order-correct (the winner is the list's own sequence):

| Experiment | N=1 | N=2 | N=3 | N=4 | N=5 |
|---|---|---|---|---|---|
| P4 | 0/4 | 0/12 | 12/24 | 0/24 | |
| P4 reversed chunk enumeration | 0/4 | 0/12 | 12/24 | 0/24 | |
| P4-learned | 4/4 | 0/12 | 0/24 | 0/24 | |
| P5-learned | 5/5 | 0/20 | 0/60 | 0/120 | 0/120 |

Chance for N items is 1/N!. N=1 in the learned fields is order-correct only because the list is one
item.

## S4 and S5: confusions

All 4 + 12 misses in S4 and 5 + 20 + 60 in S5 are longer winners that contain the list. There are no
shorter winners, no same-size wrong sets, and no negative winners.

- S4 N=1: the winner is a 2-set ([0] -> [0,2], [1] -> [1,2], [2] -> [1,2], [3] -> [1,3]).
- S4 N=2: the winner is a 3-set that contains the pair (for example [0,1] and [1,0] -> [0,1,2]).
- S5 N=1: the winner is a 3-set. N=2: a 3-set. N=3: a 4-set (for example [0,1,2] and [0,2,1] ->
  [0,1,2,3]).
- N >= n-1: the winner is the exact set, for all 24 + 24 (S4) and 120 + 120 (S5) lists.

So longer chunks steal shorter lists. The winner size is never below N, and above N whenever N <= n-2.
I did not find a size rule: the size of the stolen-list winner is N+1 in some rows and N+2 in
others (S5 N=1 -> 3). Which superset wins is not the lexicographic first either ([2] -> [1,2] in S4).

Likely mechanism (not tested here): the superset gets the same drive sum, because the unpresented items
have X = 0, while its J scales the self-excitation (.001 J f1(C)) and its inhibition weight
K(1+K^J), so it beats the exact-size chunk.

## P4: tie breaking

Permutations of one set receive equal input. The ties are exact only where the list is shorter
than 3.

- N=1 and N=2: all permutations of the list's set are equal to float precision (spread 0), in every list.
- N=3 and N=4: no list keeps an exact tie. The relative spread is up to 2.3e2 (N=3) and 4.9e2 (N=4),
  with the suppressed members at about -1e-4 and one or two members positive.
- Time course for [0,1,2,3] over its 24 permutations: all 24 are identical until t = 10; at t = 12, 8
  of 24 are positive; from t = 16, 2 of 24 stay positive and the other 22 fall to -1.4e-4 at t = 25.

A winner-take-all among identical chunks is an unstable fixed point, and float rounding (the order of
summation) splits it. The split is not order information:

- The winner is the lexicographically first permutation in 8 of 24 lists (N=3) and 3 of 24 (N=4).
- With the chunks enumerated in reverse, the winning permutation changes in all 48 lists with N = 3 or
  4. The order-correct counts stay at 12 and 0, the set-correct counts at 24 and 24.
- N=3 order-correct is 12/24 (50%, chance 16.7%) in both enumerations, a coincidence of the symmetric
  tie, not a signal. All lists of one length are the same experiment under item relabeling, so P4
  holds 4 distinct experiments, not 64.
- N=2 changes its winner between t = 10 and 15 for 2 of 12 lists ([1,2] and [2,1]: [1,2,3] ->
  [0,1,2]), another sign of a nearly neutral choice among supersets.

## P4-learned and P5-learned

W is set to the weights eq 6 would converge to: present s alone, take the stored X at the end of the
last window, then W_ij = d1 X_i / (d1 X_i + h1 sum_{k != i, k in j} X_k) over the chunk's own items.
A singleton gets W = 1, so every singleton chunk has a drive 1000x larger than at W = .001.

All 60 (P4-learned) and 320 (P5-learned) misses are the same pattern: the winner is the singleton of
the list's first item, at C of about .16 to .28. This is a large-amplitude regime, different from the
1e-7 regime of the uniform field. The first item has the largest stored X (the W* of item 0 is the largest in every chunk), so its
singleton, with W = 1, has the largest drive; this is the likely reason, not tested separately.
Longer lists never reach their own chunk.

At +5, in P5-learned N=4, the winner is no longer the singleton but the pair [first item, the item
the list lacks], for all 120 lists. In P4-learned the lists are complete and the winner holds.

The learned-W regime has max rate*dt 1.223 (P4-learned), still under 1.5 at dt 5e-5.

## Eq (6) at the Fig 13 amplitudes

Learning is effectively off. The instar gate is f2(C); the own chunk reaches C of 3e-8 to 1.7e-7 with
the uniform W, so f2 is 3e-8 to 5e-6 at its peak. Accumulating the eq 6 rate along the production
trajectory of the chunk's own sequence (double precision), for 99% of the way from W = .001 to the
fixed point:

| Chunk | Peak C | Peak f2 | Lambda per presentation | Presentations | Time units |
|---|---|---|---|---|---|
| N=1 [0] | 3.0e-8 | 2.7e-8 | 6.8e-12 | 6.7e11 | 6.7e12 |
| N=2 [0,1] | 7.3e-8 | 4.0e-7 | 8.2e-9 .. 1.7e-8 | 2.8e8 .. 5.6e8 | 4.2e9 .. 8.4e9 |
| N=3 [0,1,2] | 1.7e-7 | 5.2e-6 | 1.3e-5 .. 1.5e-5 | 3.1e5 .. 3.4e5 | 6.3e6 .. 6.9e6 |
| N=4 [0,1,2,3] | 5.5e-8 | 1.7e-7 | 1.6e-8 .. 2.0e-8 | 2.3e8 .. 2.8e8 | 5.7e9 .. 7.1e9 |

The fewest is 3.1e5 presentations (N=3). Within one session W does not move; the learned-W experiments
are a statement about the weights the rule would reach, not about weights the Fig 13 trajectory reaches.
FP32 would also absorb the increments (dW*dt is below half an ulp of .001), so the drift is accumulated
in double.

## Tests

`ListParseSelectivityTest`, 8 tests, 6 run and 2 skipped (42 s locally).

Both this class and `ListParseClosedLoopTest` are tagged `slow` and skipped by the default build: they
integrate at dt = 5e-5 (20,000 steps per time unit) over every node of the list tree, two 5-unit windows per
node, in parallel across cores, so their CPU time is far above their wall time on a 16-core laptop and a
2-core CI runner did not finish them in an hour. Run them with `./mvnw test -Dsurefire.excludedGroups=none`.
The equations they exercise keep cheap solver tests in the default build (`ListParseCircuitTest`,
`ListParseFigure13Test`); these two record the experiments' measured outcomes. `ListParseExperimentSmokeTest`
runs the same harness at three items in the default build (about 18 s on 16 cores) and checks the patterns
stated for any n: superset misses for N <= n-2 with uniform W, open loop and closed; singletons only, an open
gate and M moving to Y with W at W*; primacy with the loop open; W* counts independent of dt at two stable
steps. Recency with the loop closed does not hold at three items ([0,1,2] goes to the first item's
singleton), so only the slow class checks it.

- `s4`, `p4`, `p4Learned`, `s5`: pin the per-N set-correct counts, positive winners, the miss
  category (all supersets, or all shorter), and max rate*dt < 1.5. `p4` also pins held = 10 at N=2.
- `p4TieBreaking`: the 24-permutation time course and the reversed enumeration; asserts the winning
  permutation depends on enumeration order.
- `eq6ConvergenceTime`: asserts more than 1e5 presentations.
- `predictionSetSelectivity`: `@Disabled`, asserts the prediction (all hits) with the measured values
  in the reason.
- `p5Learned`: gated by `-Dselectivity.p5=true`; 733 s on chas lab-l, about 10 min of 16 cores.

# Closed loop: the Eq (3) top-down term on, with learning (Eqs 6 and 8)

Date: 2026-12-05. Test: `ListParseClosedLoopTest`. Same protocol as above (b = .7, dt = 5e-5, self-rate
check, read at 5N and 5 later), with `ListParseCircuit` built with `topDownFeedback = true`:
layer 6 receives `sum_j f1(C_j) M_ji` and learning is on. The step size is lowered where the
self-rate check fails (below). Production code is unchanged.

Weights, where stated:
- M* (the Eq 8 outstar fixed point): `M_ji = Y_i` at the end of chunk j's own sequence's last window,
  working memory alone, for every item i. For a subset chunk the sequence is its items in ascending order.
  This is the weights Eq 8 would converge to had the chunk been active during its sequence.
- W* is the Eq 6 instar fixed point used above.

Drift is the largest `|W - W0|` or `|M - M0|` at t = 5N, in float32 (the production state) and in a
double shadow that integrates Eqs 6 and 8 along the production trajectory (it reads the state and does not
feed back). Float32 absorbs an increment under about 6e-11 on a weight of .001.

## Prediction and verdict

Prediction, recorded before the run: with M = .001 the loop changes nothing, so selection and the superset
misses stay and f2 stays under 1e-5. Falsified by (1) set-correct above 0 at N <= n-2, (2) a winner at
C >= 1e-5, (3) W or M moving measurably.

- (1) fires once: S5 with M at M* and uniform W gives 20 of 60 at N = 3 (= n-2). S4, S5 and P4 at M = .001
  stay at 0 for N <= n-2.
- (2) does not fire in any single-list run with uniform W (largest C 1.8e-7). It fires under repeated
  presentation: P4, [0,1,2], state carried over, a winner at C = .07 at presentation 250 and .106 from 260
  (below).
- (3) is true for M and not for W in float32. M moves 1.1e-5 (1%) in P4 already with the loop open; W does
  not move in float32 and moves 3e-6 to 4e-6 in double.
- The headline "changes nothing" is also false for P4. The loop moves the winner's item set for 27 of 64
  lists and N = 3 set-correct falls from 24/24 to 2/24 (0/24 at dt 2.5e-5).

## Uniform W (W = .001)

| Run | Set-correct N=1..n | Order-correct | Winner C | Peak C | Peak f2 | Peak feedback | Float drift W / M | Double drift W / M | Winner set differs from open |
|---|---|---|---|---|---|---|---|---|---|
| S4 open | 0/4, 0/12, 24/24, 24/24 | | 8.1e-8..1.1e-7 | 1.15e-7 | 1.5e-6 | 1.5e-6 (not applied) | 0 / 0 | 8.9e-7 / 3.4e-6 | |
| S4 loop, M .001 | same | | same | 1.15e-7 | 1.5e-6 | 1.5e-6 | 0 / 0 | 8.9e-7 / 3.4e-6 | 0 (C moves by 3.5e-5, relative) |
| S4 loop, M* | 0, 0, 24, 24 | | 8.1e-8..1.1e-7 | 1.15e-7 | 1.5e-6 | 5.6e-4 | 0 / 1.2e-8 | 9.0e-7 / 2.5e-6 | 8 |
| P4 open | 0/4, 0/12, 24/24, 24/24 | 0, 0, 12/24, 0 | 9.2e-8..1.8e-7 | 1.75e-7 | 5.4e-6 | 1.1e-5 (not applied) | 0 / 1.1e-5 | 2.8e-6 / 1.1e-5 | |
| P4 loop, M .001 | 0, 0, 2/24, 24/24 | 0, 0, 0, 4/24 | 1.3e-7..1.8e-7 | 1.8e-7 | 6.0e-6 | 1.2e-5 | 0 / 1.2e-5 | 3.7e-6 / 1.4e-5 | 27 |
| P4 loop, M* | 0, 0, 0, 24/24 | 0, 0, 0, 1/24 | 1.3e-7..1.8e-7 | 1.8e-7 | 5.8e-6 | 4.1e-3 | 0 / 2.5e-7 | 4.0e-6 / 1.1e-5 | 34 |
| S5 open | 0, 0, 0, 120, 120 | | 9.6e-8..1.4e-7 | 1.56e-7 | 3.8e-6 | 3.8e-6 (not applied) | 0 / 2.9e-6 | 2.0e-6 / 7.4e-6 | |
| S5 loop, M .001 | same | | same | 1.56e-7 | 3.8e-6 | 3.8e-6 | 0 / 2.9e-6 | 2.0e-6 / 7.4e-6 | 15 |
| S5 loop, M* | 0, 0, 20/60, 120, 120 | | 9.6e-8..1.4e-7 | 1.56e-7 | 3.8e-6 | 1.4e-3 | 0 / 1.2e-7 | 2.6e-6 / 8.0e-6 | 54 |

Counts of lists whose winner differs are item sets, not chunks: in P4 the permutations of a set tie and
rounding picks among them, so the winning permutation is not a stable quantity (7 to 16 of 64 winning
chunks agree between dt 5e-5 and 2.5e-5; 53 to 61 of 64 item sets agree).

Every miss is still a longer chunk that contains the list. With M at M*, the 4-chunk supersets that win in
P4 at N = 3 contain the list too (24 of 24).

The step check at dt 2.5e-5 (rate*dt .10 to .34): S4 open, loop and M* agree on all 64 winners and on the
counts. P4 open keeps 0, 0, 24, 24; P4 loop gives 0, 0, 0, 24 (2/24 at 5e-5); P4 M* gives 0, 0, 0, 24.

Why the loop moves P4 and not S4 (consistent with the probe, not isolated): M = .001 is the same on every
item, so every active chunk writes about 1e-5 into layer 6 of every item, presented or not. At t = 15 for
[0,1,2] the unpresented item 3 has X = 2.1e-5 and Y = 1.2e-4 with the loop closed and exactly 0 open. Chunks
that contain item 3 get a little extra bottom-up drive. P4's N = 3 choice is a near tie among permutations
and 4-chunks, so that small push moves 22 of 24 winners to a containing 4-set. S4's choice is not a near
tie, and 64 of 64 winners are unchanged.

## W at the instar fixed point (W*)

W* makes the singleton of the first item the strongest chunk. Self-rate*dt fails at dt 5e-5 in S4 (6.9) and S5
(2.8), so those runs use dt 3.6e-6 (S4) and 8.3e-6 (S5), rate*dt .49 and .46; P4 is stable at 5e-5 (1.2).

| Run | Set-correct | Winners | Winner C | Peak feedback | Float drift W / M |
|---|---|---|---|---|---|
| S4 open W* | 4/4, 0, 0, 0 | first item's singleton for N = 2, 3, 4 | .10..0.20 | .80 | 0 / .40 |
| S4 loop W* | 4/4, 0, 0, 0 | first for N = 2, 3; last item's singleton for N = 4 (24) | .17..0.28 | 3.9 | 0 / .96 |
| S4 loop M* W* | 4/4, 0, 0, 0 | first for N = 2, 3; N = 4: 6 first, 18 last | .16..0.29 | 3.9 | 0 / .97 |
| P4 open W* | 4/4, 0, 0, 0; order 4/4 at N = 1 | first item's singleton | .16..0.25 | 3.1 | .065 / .39 |
| P4 loop W* | 4/4, 0, 0, 0 | first for N = 2; last item's singleton for N = 3, 4 (24, 24) | .18..0.26 | 13.6 | .13 / .99 |
| P4 loop M* W* | 4/4, 0, 0, 0 | last item's singleton for N = 2, 3, 4 | .17..0.21 | 13.9 | .12 / .99 |
| S5 open W* | 5/5, 0, 0, 0, 0 | first item's singleton | .17..0.25 | 1.95 | .012 / .40 |
| S5 loop W* | 5/5, 0, 0, 0, 0 | first for N = 2, 3; last for N = 4, 5 (120, 120) | .16..0.32 | 5.6 | .10 / .98 |
| S5 loop M* W* | 5/5, 0, 0, 0, 0 | N = 2: 18 first, 2 last; N = 3: 6 first, 48 last, 6 another; N = 4: 102 last, 18 another; N = 5: 120 last | .15..0.30 | 5.9 | .081 / .98 |

With the loop closed and W*, the gate is open (f2 = 1), M moves to about 1 within a presentation, and the
feedback is 4 to 14 against an item input of .1. The winner changes from the first item's singleton (open
loop, primacy) to the last item's (recency) for N >= 3. Neither is the list, so neither is selectivity: no
list of length 2 or more is picked in any W* run. dt check (P4 M* W*): same winner for 64 of 64 lists between dt 5e-5 and
2.5e-5. S4 M* W* at dt 3.6e-6 vs 1.8e-6: same set-correct counts, 5 of 64 winners differ (N = 4, first vs
last item's singleton: a near tie).

## Repeated presentation, naive weights

[0,1,2] presented 50 times with the loop and learning on, W = M = .001 (naive), items .1 for 1 time unit 5
apart, then a 5-unit gap. Peaks are over the presentation and its gap; drift is cumulative from the start.
"Carry-over" keeps the working memory across presentations (the 5-unit gap decays it little); "reset" zeros
the working memory and the chunks between presentations.

| Run | Presentation | Winner at 5N | Peak C | Peak f2 | Peak feedback | Float drift W / M | Double drift W / M | Y of item 3 at 5N |
|---|---|---|---|---|---|---|---|---|
| S4 carry-over | 1 | [0,1,2] | 1.15e-7 | 1.5e-6 | 1.5e-6 | 0 / 0 | 1.1e-6 / 3.8e-6 | 1.7e-5 |
| | 5 | [0,1,2] | 1.10e-7 | 1.3e-6 | 2.5e-6 | 0 / 0 | 1.6e-5 / 5.4e-5 | 1.1e-3 |
| | 9 | [0,1,2,3] | 1.07e-7 | 1.2e-6 | 2.4e-6 | 0 / 0 | 3.0e-5 / 1.0e-4 | .022 |
| | 20 | [0,1,2,3] | 1.26e-7 | 2.0e-6 | 2.0e-6 | 0 / 0 | 7.7e-5 / 2.8e-4 | .34 |
| | 50 | [0,1,2,3] | 1.26e-7 | 2.0e-6 | 2.0e-6 | 0 / 0 | 2.3e-4 / 8.4e-4 | .35 |
| P4 carry-over | 1 | [0,1,2,3] | 1.81e-7 | 6.0e-6 | 1.2e-5 | 0 / 9.7e-6 | 3.8e-6 / 1.3e-5 | 1.2e-4 |
| | 5 | [0,1,2,3] | 1.77e-7 | 5.6e-6 | 2.1e-5 | 0 / 2.0e-4 | 6.2e-5 / 2.2e-4 | 7.6e-3 |
| | 10 | [0,1,2,3] | 2.00e-7 | 8.0e-6 | 2.4e-5 | 3.5e-5 / 5.3e-4 | 1.6e-4 / 5.5e-4 | .18 |
| | 20 | [0,1,2,3] | 2.08e-7 | 8.9e-6 | 4.3e-5 | 1.6e-4 / 1.5e-3 | 3.7e-4 / 1.3e-3 | .35 |
| | 30 | [0,1,2,3] | 2.17e-7 | 1.0e-5 | 6.8e-5 | 3.6e-4 / 2.4e-3 | 6.0e-4 / 2.2e-3 | .35 |
| | 40 | [0,1,2,3] | 2.33e-7 | 1.3e-5 | 1.2e-4 | 7.2e-4 / 3.7e-3 | 8.8e-4 / 3.3e-3 | .35 |
| | 50 | [0,1,2,3] | 2.45e-7 | 1.5e-5 | 1.9e-4 | 1.0e-3 / 5.6e-3 | 1.2e-3 / 4.5e-3 | .35 |
| S4 reset | 1 .. 50 | [0,1,2] | 1.15e-7 | 1.5e-6 | 1.5e-6 | 0 / 0 | 1.1e-6 .. 5.3e-5 / 3.8e-6 .. 1.9e-4 | 1.7e-5 |
| P4 reset | 1 .. 50 | permutation of {0,1,2,3}, changes | 1.81e-7 | 6.0e-6 (constant) | 1.2e-5 .. 1.3e-5 | 0 / 9.7e-6 .. 1.9e-4 | 3.8e-6 .. 1.2e-4 / 1.3e-5 .. 6.4e-4 | 1.2e-4 |

- Within 50 presentations learning does not reach a resonance. Peak C stays under 2.5e-7 against the f2 half
  point at 1e-5, a factor of 40 away. With carry-over, P4's peak f2 rises from 6.0e-6 to 1.5e-5 (past 1e-5
  at about presentation 30) and W doubles in float32 (drift 1.0e-3). That is where the third falsifier fires
  for W. S4 does not climb at all (peak C 1.26e-7 from presentation 15 on).
- Extended to 300 presentations (`run3Extended`, `-Dclosedloop.long=300`, chas; prints, no assertion). P4 with
  carry-over keeps climbing and then takes off. Peak C: 2.5e-7 (50), 3.1e-7 (100), 4.0e-7 (170), a dip to
  2.8e-7 (190), 8.1e-7 (210), 1.7e-6 (240), then .088 at presentation 250 and 1.09e-1 from 260 to 300. After
  the takeoff f2 = 1.00, W has moved by .147 (float and double agree), M by .95, the peak feedback is 1.9 and the
  winner at the read has C = .106. The winner is [0,1,2,3], the chunk with the phantom item; the list's own
  chunk is at C = -.476. So the loop with learning does start a resonance from naive weights, after 210 to
  250 presentations, on a chunk that contains an item never presented. Caveat: this run is at dt 5e-5 and its
  max self-rate*dt is 1.81 (above 1.5), reached on the plateau. I did not rerun at a smaller dt, so the takeoff
  time and the plateau amplitude are not step-converged; the slow climb before it (rate*dt under .4) is
  covered by the dt check above.
- With reset the dynamics do not accumulate: peak C and f2 are constant, only M and W drift, by under 2e-4 and
  1.2e-4 in float32 and double.
- In float32 the S4 weights do not move at all while the double shadow shows 2.3e-4 (W) and 8.4e-4 (M):
  the production state loses everything it learns at these amplitudes, to rounding.
- The own chunk of the list goes negative in carry-over P4 (C = -6.5e-3 at presentation 50): the 4-set that
  contains the phantom item 3 suppresses it. In S4 carry-over the winner moves from [0,1,2] to
  [0,1,2,3] at presentation 9, also on the phantom item.

**The phantom item.** Item 3 is never presented. With M uniform the loop's feedback is the same on every item, so it writes a seed of about 1e-5 into its layer 6 on every presentation, and with the working memory
carried over the seed grows to Y = .35 and X = .077 by presentation 20, about as strong as the presented items
(.23 to .37). The working memory alone does the same: with items 0, 1, 2 stored and Y_3 set to 1e-5, Y_3
grows to 4.8e-5 in 40 time units with no input and no feedback (1e-3 to 4.7e-3); an empty item's X and Y loop
has gain b*e = .035 against decay .1 squared, so the zero state of an item is a saddle at the printed
constants. This is a property of Eqs 2 and 3 as ported, which I did not change.

## Answers

- Does the closed loop fix superset stealing? No. At M = .001 S4, S5 and P4 keep every miss (N <= n-2 set-correct
  stays 0). At M* it raises S5 N = 3 from 0 to 20/60 and lowers P4 N = 3 from 24/24 to 0. At W* the
  winner is a singleton, not a superset, and the list is not recovered.
- Does it give order selectivity? No. P4 order-correct is 0, 0, 0, 4/24 at M = .001 and 0, 0, 0, 1/24 at M*
  (chance at N = 4 is 1/24); P4 permutation ties are still split by rounding and the winning permutation
  changes with dt. At W* only N = 1 is order-correct.
- Does learning turn on? Not in any single-list run with uniform W: peak f2 is 1.5e-6 to 6.0e-6, W does not move in
  float32 and M moves 1e-5. With P4, the loop and the working memory carried over, f2 passes 1e-5 at about 30
  presentations and W doubles by 50, but C is still 2.5e-7; it takes off between presentations 210 and 250
  (C = .07, f2 = 1, M near 1). The resonant chunk is the 4-set with the phantom item and the list's own chunk is
  suppressed, so what turns on is a wrong chunk. S4 and the reset runs never turn on. The takeoff is at dt 5e-5
  with a plateau rate*dt of 1.8; I did not check its timing at a smaller step. At W* the gate is open from
  the start (f2 = 1), but those are the weights Eq 6 would reach, not weights it reaches.

## Tests (closed loop)

`ListParseClosedLoopTest`, 8 tests, 7 run and 1 skipped (9.7 minutes locally; `ListParseSelectivityTest`, whose
runner gained the feedback, M, dt and drift options, still passes: 8 tests, 2 skipped).
- `run1`, `run2`, `run4`: pin the set-correct and order-correct counts above, f2 under 1e-5 and no
  float32 W drift for uniform W, the W* regime's open gate and M near 1, and first-item against last-item singleton.
- `run3`: 50 presentations; asserts C stays under 1e-5, float32 does not move S4's W while the double shadow
  does, P4 carry-over's peak f2 and feedback grow, and the reset control is constant.
- `dtCheck`: set-correct and winners at dt 5e-5 and 2.5e-5 (3.6e-6 and 1.8e-6 for S4 W*); asserts the W*
  counts do not depend on dt.
- `probeUnpresentedItem`, `probeWorkingMemorySeed`: print X and Y of the unpresented item, and the working memory
  alone with a seed.
- `run3Extended`: gated by `-Dclosedloop.long=N`, prints only (300 presentations took about an hour on chas).
- Steps are lowered automatically where the self-rate check fails (`report`): S4 W* to dt/14, S5 W* to dt/6.

# Kit under the printed law (2026-12-10)

This section supersedes the P4, P4-learned, S5 and closed-loop W* results above where the numbers differ. The text
above is the legacy circuit (`ListParseMaskingField`, `ListParseCircuit`), left as it was run. RDR-099 Phase 4 moved
the tests onto the kit circuit and deleted the legacy classes (commit 749fa6c). The kit sums eq 6's competition over
every item as printed, where the legacy field summed over the chunk's own items; its instar reads X. The tests pin the
kit's counts, the legacy count beside each. Values are from the test comments and the 749fa6c reviews.

Set-correct, open loop, W uniform at .001:

| Field | Legacy | Kit |
|---|---|---|
| S4 | 0, 0, 24, 24 | 0, 0, 24, 24 |
| P4 | 0, 0, 24, 24 | 0, 4, 10, 24 |
| S5 | 0, 0, 0, 120, 120 | 0, 0, 4, 120, 120 |
| P3 (smoke test) | 0, 6, 6 | 0, 0, 6 |

The P4, S5 and P3 differences are rounding. The permutation chunks of one set start equal and FP32 rounding breaks
the tie; the winner's size then follows from that, with an order-one margin to the best chunk of the other size (P4
N = 3: 10 size-3 and 14 size-4 winners, at least 31% apart; reversing the chunk enumeration order turns the 10 into
17). The counts are one outcome of a symmetric tie, not a property of the field. P4 order-correct is 0, 2, 4, 1 on
the kit (legacy 0, 0, 12, 0).

W at the own-items fixed point W* (`instarFixedPoints`; it is the legacy reading's fixed point, not the kit's):

- Open loop, P4: the winner is the first item's singleton at N = 2, the last item's singleton at N = 3 and a
  3-item chunk at N = 4 (the first-two-item prefix at N = 3 is the n = 3 smoke field's answer). The legacy field gave the first item's singleton at every N >= 2. Set-correct is 4, 0, 0, 0
  as before, but the winner no longer holds: only N = 1 holds 5 later (legacy: all).
- Closed loop, P4: the winners are unrelated to the list. At N = 2 the winner is the singleton of an item not in the
  list ([0,1] gives [2]); at N = 3 an absent item is swapped in ([0,1,2] gives [0,3,2]). The legacy field gave the last
  item's singleton for N >= 3. Set-correct 4, 0, 0, 24: the 24 is vacuous, because every size-4 chunk has the same item
  set. With M at M* as well, the P3 smoke field is set-correct for every N = 2 list.

Closed loop, W uniform: P4 set-correct 0, 4, 11, 24 (legacy 0, 0, 2, 24), order-correct 0, 1, 1, 2 (legacy 0, 0, 0, 4);
with M at M* 0, 4, 16, 24 (legacy 0, 0, 0, 24). The loop changes the item set of the winner for 15 of 64 P4 lists, and
one N = 3 S4 list changes winner. S5 N = 3 is 4 of 60 open and closed (legacy 0), 20 of 60 at M*.

Learning: peak f2 on the P4 loop is 1.42e-5 with peak C 2.42e-7 (legacy: under 1e-5; the assertion is now under 2e-5).
Plain FP32 absorbs only part of the drift there (50 reset presentations: float W 1.0e-3 against the shadow's 1.1e-3),
where the legacy float W did not move; the S4 run still leaves float W unmoved. On the P4 repeated-presentation run
with memory reset, peak f2 grows from 1.3e-5 to 3.0e-5 over 50 presentations (2.7e-5 in plain FP32), so the legacy
"reset control is constant" does not hold on the kit with the law on; a frozen circuit with reset holds it. M moves to Y by .86
(M* and W*) and .93 (W*) in the smoke field (legacy: over .9; the assertion is now over .8).

The earlier conclusions that the closed loop gives no order selectivity and does not fix superset stealing stand. The W*
recency result and the P4 tie counts no longer stand as evidence.
