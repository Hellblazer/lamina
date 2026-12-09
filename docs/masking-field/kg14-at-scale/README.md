# lamina-377: KG14 selection at scale, three pools side by side

Bead lamina-377. Owner direction 2026-12-09: capability over reproduction; record the departure from print (RDR-100).
Commit: `9443e0a` (to be filled in).
Code: `Kg14Selection` (the three pools), `SoftmaxMasking`/`SoftmaxMaskPass`, an optional normalizer on `FactoredMasking`,
the harness `Kg14AtScale` (test tree). Tests: `Kg14SelectionTest`, `Kg14AtScaleTest`. The printed pool stays the default; `Kg14BitIdentityTest` is unchanged and green.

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

Exact pick (every list at 64, 205, 1,099; sample at 3,609):

| pool | 64 (seeds 5-9) | 205 (seeds 5-9) | 1,099 (seeds 5-9) | 3,609 seed 5 | 3,609 seed 6 |
| --- | --- | --- | --- | --- | --- |
| chosen | 64/64 each | 205/205 each | 1,099/1,099 each | 460/460 | 381/460 (Wilson 95% .791-.860) |
| A | 64/64 each | 205/205 each | 1,099/1,099 each | 460/460 (.992-1.000) | 460/460 (.992-1.000) |
| B | 64/64 each | 205/205 each | seeds 5-8 full; seed 9 1,092/1,099 | not run | not run |

Size breakdown of the 3,609-chunk sample (460 lists a field), lists of 1, 2, 3 and 4 items: seed 5: 2, 11, 68, 379; seed 6: 2, 6, 79, 373.
About 82% are 4-item lists; across both seeds only 4 are 1-item lists and 17 are 2-item lists. The sample says little about short lists, and CHOSEN's
79 failures are every sampled 3-item list of seed 6: a whole stratum, not a random rate. The third run (below) covers the strata directly.

Steals by kind: chosen at 3,609, seed 6: 79 superset (all of the list plus one unpresented item, 3-item lists stolen by a 4-item chunk), no other kind, none with
no pick. B at 1,099, seed 9: 7 superset steals, the 1-item lists 0 to 6, each taken by a 2-item chunk containing the item and item 0 (`records-sampled/misses.tsv`). Everything else: zero of every kind.

Order and 20% noise at 205 chunks (`records/order-noise.tsv`, the `Kg14Capability` definitions; our re-implementation reproduces its CHOSEN seed 5 exactly): order 3,080/3,080 for all pools on all seeds.
Noise 20%, seeds 5-9: chosen and A identical (.9788 .9724 .9802 .9766 .9683, A is the same field at 205 chunks); B higher on every seed (.9907 .9885 .9924 .9915 .9839).

Step cost, batch 1, ns per step (min of 5 timings): 205 chunks chosen 6,406, A 6,402, B 6,805; 1,099 chunks 34,586, 34,507, 36,653; 3,609 chunks 115,348, 115,418, 122,465.
B costs about 6% more (an exp per chunk per step). A costs nothing per step, but A reaches the readout later: median readout step at 3,609 chunks is 2,633 for A and 1,699 for chosen (its inhibition is weaker, so chunks take off later), so A's time to a pick is longer.
Order and noise at 205 chunks cannot tell A from chosen: A is the printed field at 205 chunks, so the numbers are identical by construction (the field is the same, bit for bit).

Bar. The declared bar (exact on every list at 64, 205, 1,099 and 3,609 on seeds 5-9, order and noise at 205 no worse than chosen) was relaxed by the owner at 3,609 to a sample
(no failure in 460 lists, 95% upper bound below 1%) on seeds 5 and 6.
- A meets it: 0 failures in 460 on each seed, upper bound .65% each (.32% pooled); everything else exact; order and noise equal to chosen.
- chosen does not: 79 failures in 460 on seed 6 (upper bound 20%).
- B does not: 7 steals at 1,099 chunks, seed 9; not carried to 3,609.
The sample is not the declared bar; seeds 7-9 at 3,609 chunks were not run.

### Stratified run, A at 3,609 chunks (`records-strata/strata.tsv`)

Every stored list of 1 to 3 items (585 a field: 9, 72 and 504; the coordinator's count of 594 is a miscount) and 300 random 4-item lists, seeds 5 and 6, all as one batch. Exact picks, 95% Wilson interval, one-sided exact failure upper bound:

| list length | lists per seed | seed 5 | seed 6 | Wilson 95% | failure upper bound 95% (per seed) |
| --- | --- | --- | --- | --- | --- |
| 1 | 9 | 9/9 | 9/9 | .701-1.000 | 28.3% |
| 2 | 72 | 72/72 | 72/72 | .949-1.000 | 4.1% |
| 3 | 504 | 504/504 | 504/504 | .992-1.000 | .59% |
| 4 (sample) | 300 | 300/300 | 300/300 | .987-1.000 | .99% |

No steal of any kind in any stratum. The 3-item stratum, the one chosen fails entirely on seed 6, is complete and exact for A on both seeds. The 1-item stratum has only 9 lists, so its bound is loose (it is an enumeration, not a sample: all nine were exact).

## Why B cannot do what it was built for

The race between a list's chunk and its one-item-longer superset is decided while c is about .01 to .03 (`records-sampled/trace`). There
g(c) is about c², so βg is .001 to .03: e^{βg} is 1 and the softmax is the printed mean pool. The pool only sharpens (βg 1.7) after the winner has taken off, too late to
change it. B also drops the printed self-inhibition (K = J), which is part of what slows larger chunks in the printed field; with it gone, B steals at 205 chunks on a dev seed (seed 0, 20 lists). The trace
`trace-B-n5-s0-c5.tsv` shows that race.
