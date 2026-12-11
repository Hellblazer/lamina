# lamina-8t0 Phase A: the baseline and the learned arm on a full test set at 516 to 3,609 chunks

Declared 2026-12-10, before any scored run of this study. The cost pilot (below) ran first; it scored nothing in the field sizes under test.
Phase B (the competition arms) is not part of this study.

## Verdict (2d430d4)

Bar: exact pick on every scored list, Wilson lower bound of at least .95 per list length and field size. The structured baseline field is exact on every scored list at n = 6 and 7
(2,580 of 2,580 and 3,795 of 3,795) and fails at n = 8 and 9 at length 3 (40% of lists, every miss a superset with one extra item) and at length 1 (20%); the failures are all-or-nothing by draw (two of five draws lose every length-3 list).
RDR-099's learner, trained at the field size, does not reach the bar: at n = 6 it picks 2,491 of 2,580 exactly and fails at length 3 (6.7% miss); at n = 7, after 6 passes and not settled,
it fails at lengths 2, 3 and 4 and does worse than the baseline. Most of its misses are the same items in another order (886 of 971 at n = 6 and 7); the superset steal is nearly gone, and order confusion replaces it.
n = 8 and 9 were not run for the learned arm (cost rule). A further n = 7 run to the plateau rule is running (lamina-8t0); no result from it is recorded here.
The full verdict, with the departures and caveats, is under "Verdict" below.

## Question

The KG14-shaped field (`Kg14Params.CHOSEN`: E = 1, F = 10, L = 17.7828, H = 562.341, off-surround reading, step 2^-8) picks the exact list at 205
chunks (1025 of 1025 on fresh draws, `docs/masking-field/kg14-out-of-sample`). On the lamina-8jf hold-out at n = 6 to 9 items (516 to 3,609
chunks) a chunk one item longer wins late on short lists, 71 of 80 (`docs/masking-field/kg14-scale-study`), and that hold-out scored only four
prefix lists. This study scores every list of length 1 to 3 and a seeded sample of length 4, for the current field and for RDR-099's learned
setup trained at the field size.

## Test set

Per field size n = 6, 7, 8, 9 (n items, one chunk per ordered list of 1 to 4 items: 516, 1,099, 2,080, 3,609 chunks) and per fresh weight draw
(seeds 5, 6, 7, 8, 9; `Kg14Fixture.field(seed, n)`):

- every list of length 1 to 3: n + n(n-1) + n(n-1)(n-2) = 156, 259, 400, 585 lists;
- a uniform random sample without replacement of 500 lists of length 4, seeded by (n, seed). The field has 360 lists of length 4 at n = 6, so
  the sample there is all 360. At n = 7, 8, 9 the field has 840, 1,680, 3,024;
- the four prefix lists 0 / 0 1 / 0 1 2 / 0 1 2 3 (the lamina-8jf hold-out's own lists) as the continuity row. They are scored in every draw; a
  prefix list that the sample leaves out (0 1 2 3) is scored but belongs to the continuity row only.

Per cell the lists are pooled over the five draws: at length 1 that is 30, 35, 40, 45 lists at n = 6 to 9; at length 4, 1,800 at n = 6 and 2,500 at
n = 7 to 9. The draws are independent weight fields; the lists inside a draw are not independent trials (they share one field), so a Wilson
interval over the pooled lists is narrower than the draw-to-draw spread supports. Reported as a convention, with the per-draw counts in the trial
files.

The old hold-out's draws (seeds 0 to 4, the same four prefix lists at n = 6 to 9: 80 trials) are rescored for the baseline field as a second
continuity row; it must reproduce 71 of 80 (`docs/masking-field/kg14-scale-study/summary.txt`).

## Pick rule and exactness

Pick: the first step end at which some c exceeds .2, the largest c then, ties to the lowest chunk index, no pick by t = 30 (`Kg14Readout`, the
rule of lamina-8jf and `Kg14OutOfSample`). Step 2^-8, FP32, the circuit read in batches of at most 512 lists (each list from rest).

Exact:

- untrained fields: the picked chunk is the list's own chunk (the chunk whose order is the list; one per ordered list);
- the trained field: the picked chunk carries the list's committed identity, the tag the teacher gave it in training (`IdentityTags`). A list the
  learner never gave a chunk to has no exact pick.

A miss is classed by the item set of the identity the picked chunk stands for, against the presented list's set: superset with one extra item
(`SUPER1`), superset with two or more, proper subset, the same items in another order, any other set, no pick. Tables report superset +1 against
all others; the trial files carry the full class.

## Arms

| arm | field | pool | learning | role |
| --- | --- | --- | --- | --- |
| `base` | the structured field, `Kg14Fixture.field(seed, n)` (KG14 eq 8 with one r per list size; the lamina-8jf field) | printed | none | the baseline |
| `start` | the learned arm's own starting weights, `Kg14CapabilityLearned.calibratedField` (eq 8, one r per chunk) | printed | none | second reading of "calibrated start weights, no learning" |
| `learn` | `resetfastwm`, trained at the field size, frozen weights, no teacher, no search | printed | yes | the learned arm |
| `base-sn`, `learn-sn` | the same two fields read through `Kg14Selection.sizeNormalized()` (masking normalizer held at its 205-chunk value) | held at n = 5 | none further | reference only: this is lamina-8jf's CF-N lesion, which is not a Phase B arm and is not adopted; it is here because RDR-099's harness holds this pool at every size |

The learned arm is RDR-099's `resetfastwm` (`docs/masking-field/rdr-099/capability/calibrated-start/eligibility-wm`): instar eq 12 at alpha 1.0,
identity reset, fast commit A = 1000, eligibility read from working memory at the end of the presentation, calibrated start per chunk, trial
horizon 300, plateau rule of 3 unchanged checkpoints (a checkpoint every pass), at most 100 passes, one trial per list per pass in index order.
Training covers every list in the field: 516, 1,099, 2,080, 3,609 trials per pass.

One difference from RDR-099's harness, chosen here and not a reading of the brief: RDR-099's trainer and scorer hold the masking normalizer at
its 205-chunk value (`Kg14Selection.sizeNormalized()`; the printed rule bit for bit at n = 5, CF-N above it). Training with it at n = 6 to 9
would build the CF-N cure into the learned arm, so the arm here trains and reads with the printed pool, and the only change from `base` is the
weights. The trained weights are also read through the held pool (`learn-sn`) as a reference. Training with the held pool is not run.

Seeds: the start draw and the trial order are those of `Kg14CapabilityCalibrated` (the order is list-index order, the seed fixes the start draw).

## Bar

Exact pick on every scored list, reported per list length and field size. A pass at a length and size is a Wilson 95% lower bound of at least .95
on the exact rate, pooled over the five draws. A cell that has no miss but too few lists to reach .95 even when every pick is exact (length 1:
30 to 45 lists, all exact gives .886 to .921) is reported as "no miss, underpowered", not as a pass. The count of misses is reported with every
cell whatever the bar says.

## Cost rule

The pilot measures the learner's cost per step and per trial at n = 6 to 9 and the passes it needs at n = 5. If the full learned arm at n = 9
(five draws, in parallel threads) exceeds about 8 hours on one lab-l grant, n = 6 and n = 7 are run in full and the estimates for n = 8 and 9 are
reported, and the study stops there for the owner's decision. The test set is not cut. The untrained arms (`base`, `start`, `base-sn`) are run at
all four sizes.

## Files

`run.sh` (under `lab-remote`), `Kg14ScaleLearned` and `Kg14ScaleLearnedTest` in `src/test/java/com/hellblazer/lamina/cortical/kg14/`. Results are
written per arm and field size as each draw ends: `trials-<arm>-n<N>.tsv`, `train-n<N>-seed<S>.log` (one line per pass), `learned-n<N>-seed<S>.bin`
(frozen weights and tags, for rescoring), `tables.md` (the tables below, regenerated from the trial files by `report`).

## Cost pilot (run before the scored runs; qwent, lab-m, uncontended)

First 12 trials of pass 1 of `resetfastwm` at seed 5, and the batched readout of 512 lists.

| n | chunks | us per step | one 512-list readout batch | one assignment checkpoint | baseline scoring of one draw |
| --- | --- | --- | --- | --- | --- |
| 5 | 205 | 8.7 | 3.2 s | 3 s | 3.1 s |
| 6 | 516 | 21.3 | 19.0 s | 38 s | 32.9 s |
| 7 | 1,099 | 44.2 | 39.5 s | 118 s | 67.3 s |
| 8 | 2,080 | 84.3 | 71.5 s | 358 s | 122.9 s |
| 9 | 3,609 | 145.3 | 132.0 s | 1,056 s | 313.0 s |

Time per step grows with the chunk count and trials per pass grow with it too, so a pass costs about the square of the chunk count. The n = 5
profile (4 passes) was the basis of the first estimate (about 7 min per draw at n = 6, 1.5 h at n = 8, 4.4 h at n = 9). It was too low: at n = 6 the
learner needs 5 to 6 passes, and at n = 7 it had not settled after 6.

Measured at n = 7 (five draws in parallel threads, qwent lab-m, contended by other agents' runs): pass 1 about 9.4 M steps per draw, passes 2 to 6
about 15 to 19 M steps, 14 to 16 minutes per pass with the assignment checkpoint, 5,100 to 5,500 s for six passes. Scaling by the square of the
chunk count from n = 7 (x3.6 at n = 8, x10.8 at n = 9) and taking six passes, with five draws in parallel on a grant with at least five free
cores: n = 8 about 5 h, n = 9 about 15 h. If n = 8 and n = 9 also need more than six passes, as n = 7 does, these are floors. n = 9 is over the
8 h line, so the cost rule applies: n = 6 and n = 7 were run, n = 8 and n = 9 for the learned arm were not, and the study stops here for the
owner's decision.

## Run record

- Untrained arms (`base`, `start`, `base-sn`, and the continuity rows `base-c`, `base-sn-c`): all four sizes, five draws, complete.
- `learn` and `learn-sn` at n = 6: five draws, each settled (5 to 6 passes, `train-n6-seed*.log`).
- `learn` and `learn-sn` at n = 7: five draws, each stopped after pass 6 and not settled. This departs from the declared rule (plateau of three
  quiet checkpoints, at most 100 passes). The first run of n = 7 ran to pass 6 with churn 6 to 11 per pass (the count of chunks whose committed
  identity changed) and no sign of reaching three quiet checkpoints; it was stopped to bound the cost, and the run was repeated with a stop file
  that keeps the last pass's weights (identical pass-1 to pass-6 lines, the learner is deterministic). The n = 7 learned numbers below are the
  weights after 6 passes. Whether more passes would raise them is not measured; the miss rate was still falling slowly (pass 6: 1,077 to 1,082
  chunks committed out of 1,099, 170 to 210 trials per pass ending with no winner).
- Run on qwent (lab-m grant, `nxtest@qwent-test`); the first attempt on lab-l was not placed within 12 minutes because two other agents held lab-l.

## Results

Wilson 95% over lists pooled across the five draws (a convention; see Test set). `tables.md` has every arm, the per-draw counts and the miss classes;
the trial files in `results/` have every list.

### Baseline: the structured field, no learning (`base`, printed pool)

### base: the structured field (the lamina-8jf field), printed pool, no learning

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, length 1 | 30 | 30 | 0 | 0.0000 [0.0000, 0.1135] | 0 | 0 | no miss, underpowered (all exact gives lower 0.886) |
| n 6, length 2 | 150 | 150 | 0 | 0.0000 [0.0000, 0.0250] | 0 | 0 | PASS |
| n 6, length 3 | 600 | 600 | 0 | 0.0000 [0.0000, 0.0064] | 0 | 0 | PASS |
| n 6, length 4 | 1800 | 1800 | 0 | 0.0000 [0.0000, 0.0021] | 0 | 0 | PASS |
| n 6, all scored lists | 2580 | 2580 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 7, length 1 | 35 | 35 | 0 | 0.0000 [0.0000, 0.0989] | 0 | 0 | no miss, underpowered (all exact gives lower 0.901) |
| n 7, length 2 | 210 | 210 | 0 | 0.0000 [0.0000, 0.0180] | 0 | 0 | PASS |
| n 7, length 3 | 1050 | 1050 | 0 | 0.0000 [0.0000, 0.0036] | 0 | 0 | PASS |
| n 7, length 4 | 2500 | 2500 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 7, all scored lists | 3795 | 3795 | 0 | 0.0000 [0.0000, 0.0010] | 0 | 0 | PASS |
| n 8, length 1 | 40 | 32 | 8 | 0.2000 [0.1050, 0.3476] | 8 | 0 | FAIL |
| n 8, length 2 | 280 | 280 | 0 | 0.0000 [0.0000, 0.0135] | 0 | 0 | PASS |
| n 8, length 3 | 1680 | 1008 | 672 | 0.4000 [0.3768, 0.4236] | 672 | 0 | FAIL |
| n 8, length 4 | 2500 | 2500 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 8, all scored lists | 4500 | 3820 | 680 | 0.1511 [0.1409, 0.1619] | 680 | 0 | FAIL |
| n 9, length 1 | 45 | 36 | 9 | 0.2000 [0.1090, 0.3382] | 9 | 0 | FAIL |
| n 9, length 2 | 360 | 360 | 0 | 0.0000 [0.0000, 0.0106] | 0 | 0 | PASS |
| n 9, length 3 | 2520 | 1512 | 1008 | 0.4000 [0.3810, 0.4193] | 1008 | 0 | FAIL |
| n 9, length 4 | 2500 | 2500 | 0 | 0.0000 [0.0000, 0.0015] | 0 | 0 | PASS |
| n 9, all scored lists | 5425 | 4408 | 1017 | 0.1875 [0.1773, 0.1981] | 1017 | 0 | FAIL |

Per draw, the misses at n = 8 and 9 are all-or-nothing: draws 6 and 8 miss every length-3 list (0 of 336, 0 of 504), the other three draws
miss none; length 1 misses all in draw 9. Every miss is a superset with one extra item. The pooled rate is therefore the share of draws, not a
per-list rate. Lengths 2 and 4 are exact everywhere. Length 4 has no one-longer chunk to steal.

Continuity rows. The old hold-out's draws (seeds 0 to 4) with the four prefix lists: `base` gives 71 of 80 (9 misses at n = 6 to 9: 1, 2, 2, 4;
all superset +1), the number lamina-8jf reported. On the new draws (seeds 5 to 9) the same four lists give 74 of 80 (0, 0, 3, 3 misses). The
CF-N pool gives 80 of 80 on both sets.

### Calibrated start, no learning (`start`)

The learned arm's own starting weights (eq 8 per chunk) pick the exact list on 253 of 2,580 (n = 6), 324 of 3,795, 344 of 4,500, 388 of 5,425
lists (9.8, 8.5, 7.6, 7.2%). That field does not identify lists at all before learning, so "calibrated start weights, no learning" is not the
useful baseline; `base` is.

### Learned arm: `resetfastwm` at the field size (`learn`, printed pool, frozen weights)

### learn: resetfastwm trained at the field size, printed pool, frozen weights

| n, length | lists | exact | misses | miss rate, Wilson 95% | superset +1 | other | bar (Wilson lower of exact >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, length 1 | 30 | 30 | 0 | 0.0000 [0.0000, 0.1135] | 0 | 0 | no miss, underpowered (all exact gives lower 0.886) |
| n 6, length 2 | 150 | 150 | 0 | 0.0000 [0.0000, 0.0250] | 0 | 0 | PASS |
| n 6, length 3 | 600 | 560 | 40 | 0.0667 [0.0493, 0.0895] | 0 | 40 | FAIL |
| n 6, length 4 | 1800 | 1751 | 49 | 0.0272 [0.0207, 0.0358] | 0 | 49 | PASS |
| n 6, all scored lists | 2580 | 2491 | 89 | 0.0345 [0.0281, 0.0423] | 0 | 89 | PASS |
| n 7, length 1 | 35 | 35 | 0 | 0.0000 [0.0000, 0.0989] | 0 | 0 | no miss, underpowered (all exact gives lower 0.901) |
| n 7, length 2 | 210 | 194 | 16 | 0.0762 [0.0474, 0.1202] | 0 | 16 | FAIL |
| n 7, length 3 | 1050 | 611 | 439 | 0.4181 [0.3886, 0.4482] | 61 | 378 | FAIL |
| n 7, length 4 | 2500 | 2073 | 427 | 0.1708 [0.1566, 0.1861] | 0 | 427 | FAIL |
| n 7, all scored lists | 3795 | 2913 | 882 | 0.2324 [0.2192, 0.2461] | 61 | 821 | FAIL |

n = 7 is the weights after 6 passes, not settled (see Run record). Of the 971 misses at n = 6 and 7 together, 886 are the same items in another
order (the picked chunk carries a permutation of the presented list), 61 are a superset with one extra item (all at n = 7, none at n = 6) and 24
are other sets. Reading the trained weights through the held 205-chunk pool (`learn-sn`) changes little: 79 vs 89 misses at n = 6, 853 vs 882 at
n = 7, and it removes the 61 superset steals. So in the trained field the +1 superset steal is nearly gone, and order confusion takes its place.

## Verdict

Bar: exact pick on every scored list, Wilson lower bound of at least .95 per length and size.

- Baseline, n = 6 and 7: every scored list exact (2,580 of 2,580 and 3,795 of 3,795; Wilson upper miss .0015 and .0010). Length 1 cannot reach the
  bar for lack of lists. Baseline, n = 8 and 9: fails at length 3 (40% of lists, every miss a +1 superset) and at length 1 (20%), exact at
  lengths 2 and 4. The failure is a property of the draw as much as of the length: two of five draws at n = 8 and 9 lose every length-3 list.
  The 71 of 80 on the old hold-out understated the n = 6 and 7 behaviour on new draws and matched n = 8 and 9 only in part (74 of 80).
- Learned arm, n = 6: fails at length 3 (6.7% miss), passes at lengths 2 and 4, overall 2,491 of 2,580 (Wilson lower bound for exact: .958).
  No superset steals.
- Learned arm, n = 7 (6 passes, not settled): fails at lengths 2, 3, 4 (7.6%, 41.8%, 17.1%). It is worse than the baseline at the same size.
- Learned arm, n = 8 and 9: not run (cost rule).

RDR-099's learner does not reach the bar at 516 chunks and does worse at 1,099 within the passes it was given. About one trial in six at n = 7
(170 to 210 of 1,099 per pass) still ends with no winner at pass 6, and churn was 6 to 11 per pass, so the plateau rule that stopped it at n = 5
after four passes has not been met. Which cause dominates (too few passes, the commit gain, the horizon of 300, the printed pool) was not
tested.

## Departures and caveats

- Printed pool for the learned arm (RDR-099 holds the 205-chunk pool); `learn-sn` reads the same weights both ways.
- n = 7 trained 6 passes instead of to a plateau.
- Seeds 5 to 9 were used for every size, so the draws share seeds across sizes but not weights.
- Length 4 at n = 7 to 9 is a sample of 500 of 840, 1,680, 3,024 lists, the same sample for every arm in a draw.
- The Wilson intervals pool lists that share a field; they are narrower than the draw-to-draw spread supports.
- Main code was not changed. Test-side files only: `Kg14ScaleLearned`, `Kg14ScaleLearnedTest`.
