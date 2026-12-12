# lamina-377: KG14 selection at scale, three pools side by side

Bead lamina-377. Owner direction 2026-12-09: capability over reproduction; record the departure from print (RDR-100).
Run code commit: `9443e0a`.
Code: `Kg14Selection` (the three pools), `SoftmaxMasking`/`SoftmaxMaskPass`, an optional normalizer on `FactoredMasking`,
the harness `Kg14AtScale` (test tree). Tests: `Kg14SelectionTest`, `Kg14AtScaleTest`. The printed pool stays the default; `Kg14BitIdentityTest` is unchanged and green.

Correction, 2026-12-12 (lamina-mi8). All three pools are unchanged by relabeling the items, so within one draw every list of one length has one
outcome: the lists are replicas of one trial, and the counts of lists below are counts of draws in disguise. A draw at one list length is the unit
of evidence. This README now reports draws; the list counts stay as recorded, next to them. `summarize.py` prints the per-draw table (section
DRAWS) from the existing record files; nothing was rerun. See `Kg14DrawOutcomes` for why, and `kg14-scale-learned/README.md` for the same
correction to the learned study's baseline rows.

## Pools

- chosen: KG14 eq 6 as printed, gains `Kg14Params.CHOSEN`.
- A, size-normalized: the masking normalizer D_J is the printed one of the 205-chunk field (S(5) + |J| T(5)), so one active
  chunk's inhibition does not fall as chunks are added. Identity at 205 chunks (tested bit for bit). Source: lamina-8jf's CF-N diagnostic made a rule.
  New parameters: one (the reference item count, 5, the size CHOSEN was calibrated at). No refit gain.
- B, softmax pool: `m_J = Σ_{K≠J} ω_JK e^{βg_K} g_K / Σ_{K≠J} ω_JK e^{βg_K}`, `β = 4 ln N`. Carandini and Heeger 2011
  normalization over a softmax pool, with the temperature rule of Ramsauer et al. 2020 (inequality 302, Δ = g(1) = .5). K = J excluded. CHOSEN gains reused.
  New parameters: one constant (κ = 4, derived, not fitted).

## Runs

Records are in `records/` (first run, exhaustive, interrupted), `records-sampled/` (second run) and `records-strata/` (third run). `records/*.tsv` were rebuilt
from the first run's stdout, `records/first-run-stdout.log`, because the run was interrupted before its fetch; its per-list `misses.tsv`
was lost and B's one failing field was rerun in `records-sampled/`. Host: qwent, `lab-m`. `summarize.py` prints the tables.

First run (every list of every field, seeds 5-9): 64, 205 and 1,099 chunks, all three pools, complete. The 3,609-chunk part was stopped after the owner
changed the design to a random sample; nothing from it is reported. Second run: at 3,609 chunks, 460 random stored lists per field (sample fixed by seed
and size), seeds 5 and 6, chosen and A. B was dropped for its steals at 1,099 chunks.

Sizes: n = 4, 5, 7, 9 items give 64, 205, 1,099 and 3,609 chunks. 1,099 chunks stands in for the bead's 1,000.

## Results

Exact draws (a draw is exact at a list length when every scored list of that length is; Wilson 95% over draws in brackets). The lists scored are
every list at 64, 205 and 1,099 chunks (seeds 5 to 9) and a sample at 3,609 (seeds 5 and 6):

| pool | 64 chunks, 5 draws | 205, 5 draws | 1,099, 5 draws | 3,609, 2 draws (seeds 5, 6) |
| --- | --- | --- | --- | --- |
| chosen | exact at every length in 5 of 5 [.566, 1.000] | 5 of 5 [.566, 1.000] | 5 of 5 [.566, 1.000] | length 3: exact in 1 of 2 [.095, .905] (seed 6 misses every sampled 3-item list, 79 of 79); lengths 1, 2, 4: 2 of 2 [.342, 1.000]; every length: 1 of 2 |
| A | 5 of 5 [.566, 1.000] | 5 of 5 [.566, 1.000] | 5 of 5 [.566, 1.000] | 2 of 2 at every length [.342, 1.000] |
| B | 5 of 5 [.566, 1.000] | 5 of 5 [.566, 1.000] | length 1: 4 of 5 [.376, .964] (seed 9 misses all 7 one-item lists); lengths 2 to 4: 5 of 5 | not run |

As recorded, lists exact (this counts replicas): chosen 64/64, 205/205 and 1,099/1,099 each draw, 460/460 (seed 5) and 381/460 (seed 6, 79 misses);
A 64/64, 205/205, 1,099/1,099 each draw, 460/460 on seeds 5 and 6; B 64/64, 205/205 each draw, 1,099/1,099 on seeds 5 to 8 and 1,092/1,099 on seed 9.
No cell (candidate, size, draw, length) has two outcomes.

Size breakdown of the 3,609-chunk sample (460 lists a field), lists of 1, 2, 3 and 4 items: seed 5: 2, 11, 68, 379; seed 6: 2, 6, 79, 373
(reproduced from `Kg14AtScale.sampleOf`). About 82% are 4-item lists. CHOSEN's 79 failures are every sampled 3-item list of seed 6: one draw at
length 3, not 79 independent failures. The third run (below) covers the length strata directly.

Steals by kind: chosen at 3,609, seed 6: 79 superset (all of the list plus one unpresented item, 3-item lists stolen by a 4-item chunk), no other kind, none with
no pick. B at 1,099, seed 9: 7 superset steals, the 1-item lists 0 to 6, each taken by a 2-item chunk containing the item and item 0 (`records-sampled/misses.tsv`). Everything else: zero of every kind.

Order and 20% noise at 205 chunks (`records/order-noise.tsv`, the `Kg14Capability` definitions; our re-implementation reproduces its CHOSEN seed 5 exactly): order 3,080/3,080 for all pools on all seeds.
Noise 20%, seeds 5-9: chosen and A identical (.9788 .9724 .9802 .9766 .9683, A is the same field at 205 chunks); B higher on every seed (.9907 .9885 .9924 .9915 .9839).
The order score compares each list's chunk with the chunks of the same items in other orders: 3,080 pairs a seed (205 lists; the lists of 2, 3 and 4 items have 1, 5 and 23 other orders, 20 x 1 + 60 x 5 + 120 x 23). The field and the working memory are unchanged
by relabeling the items, so a pair is one of 29 classes (list length and permutation: 1 + 5 + 23), each class repeated 20, 60 or 120 times in a draw with one outcome. The record holds only the totals, so the per-class
outcomes cannot be recomputed from it and were not rerun. What 3,080 of 3,080 on each of the 5 seeds is evidence of: in each of 5 draws every one of the 29 classes was ordered correctly, which is no failure in 5 draws (Wilson lower bound .566 over draws for
the claim "the own-order chunk wins in a draw"), and no more than that; it is not 3,080 independent successes, and 15,400 pairs over the five seeds are 145 outcomes. It supports "order was never wrong in the draws tried", not an order rate near 1 with a tight bound. The noise score adds random amplitudes to each list and presentation, which breaks the symmetry, so its presentations are not replicas of each other (they still share the draw's field).

Step cost, batch 1, ns per step (min of 5 timings): 205 chunks chosen 6,406, A 6,402, B 6,805; 1,099 chunks 34,586, 34,507, 36,653; 3,609 chunks 115,348, 115,418, 122,465.
B costs about 6% more (an exp per chunk per step). A costs nothing per step, but A reaches the readout later: median readout step at 3,609 chunks is 2,633 for A and 1,699 for chosen (its inhibition is weaker, so chunks take off later), so A's time to a pick is longer.
Order and noise at 205 chunks cannot tell A from chosen: A is the printed field at 205 chunks, so the numbers are identical by construction (the field is the same, bit for bit).

Bar. The declared bar (exact on every list at 64, 205, 1,099 and 3,609 on seeds 5-9, order and noise at 205 no worse than chosen) was relaxed by the owner at 3,609 to a sample
(no failure in 460 lists, 95% upper bound below 1%) on seeds 5 and 6. Over lists that bound was .65% a seed; the lists of a draw and length are replicas, so the
bound holds for those two draws and says little about draws: with 2 draws at 3,609 chunks and no failure, the Wilson lower bound for the exact rate is .342 and the one-sided exact
upper bound for the failure rate is .776; with 5 draws it is .566 and .451. A bar of .95 over draws needs at least 73 draws.
- A: no failure in any draw at any size or length, 2 of 2 draws at 3,609 chunks and 5 of 5 at 64, 205 and 1,099; order and noise equal to chosen. That is the record of what was run, and it
  is weak evidence that A holds at 3,609 chunks: two draws.
- chosen: fails at 3,609 chunks in 1 of 2 draws, at length 3 (seed 6).
- B: fails at 1,099 chunks in 1 of 5 draws, at length 1 (seed 9: 7 steals, all the one-item lists); not carried to 3,609.
The sample is not the declared bar; seeds 7-9 at 3,609 chunks were not run.

### Stratified run, A at 3,609 chunks (`records-strata/strata.tsv`)

Every stored list of 1 to 3 items (585 a field: 9, 72 and 504; the coordinator's count of 594 is a miscount) and 300 random 4-item lists, seeds 5 and 6, all as one batch.
The lists of a draw and length share one outcome, so the evidence is 2 draws at each of four lengths, all exact. Wilson 95% over the 2 draws is .342 to 1.000 at every length; the
list columns are the recorded counts and bounds, which are bounds for these two draws only. The records were written with the columns `wilsonLo`, `wilsonHi` and `failureUpper95`; the harness now writes one `cell` column (exact, miss or mixed) per draw and length in `strata.tsv`, and `drawAllExact` in `sample.tsv`, and leaves intervals to `summarize.py`:

| list length | lists per seed | seed 5 | seed 6 | draws exact | Wilson 95% over lists (recorded) | failure upper bound 95% over lists (recorded, per seed) |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 9 | 9/9 | 9/9 | 2 of 2 | .701-1.000 | 28.3% |
| 2 | 72 | 72/72 | 72/72 | 2 of 2 | .949-1.000 | 4.1% |
| 3 | 504 | 504/504 | 504/504 | 2 of 2 | .992-1.000 | .59% |
| 4 (sample) | 300 | 300/300 | 300/300 | 2 of 2 | .987-1.000 | .99% |

No steal of any kind in any stratum. The 3-item stratum, the one chosen fails entirely on seed 6, is complete and exact for A on both seeds: A is exact at length 3 in the draw
where chosen misses it. The 1-item stratum has only 9 lists a draw, an enumeration, all nine exact.

## Why B cannot do what it was built for

The race between a list's chunk and its one-item-longer superset is decided while c is about .01 to .03 (`records-sampled/trace`). There
g(c) is about c², so βg is .001 to .03: e^{βg} is 1 and the softmax is the printed mean pool. The pool only sharpens (βg 1.7) after the winner has taken off, too late to
change it. B also drops the printed self-inhibition (K = J), which is part of what slows larger chunks in the printed field; with it gone, B steals at 205 chunks on a dev seed (seed 0, 20 lists). The trace
`trace-B-n5-s0-c5.tsv` shows that race.
