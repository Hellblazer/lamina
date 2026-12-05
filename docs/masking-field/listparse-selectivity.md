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

- `s4`, `p4`, `p4Learned`, `s5`: pin the per-N set-correct counts, positive winners, the miss
  category (all supersets, or all shorter), and max rate*dt < 1.5. `p4` also pins held = 10 at N=2.
- `p4TieBreaking`: the 24-permutation time course and the reversed enumeration; asserts the winning
  permutation depends on enumeration order.
- `eq6ConvergenceTime`: asserts more than 1e5 presentations.
- `predictionSetSelectivity`: `@Disabled`, asserts the prediction (all hits) with the measured values
  in the reason.
- `p5Learned`: gated by `-Dselectivity.p5=true`; 733 s on chas lab-l, about 10 min of 16 cores.
