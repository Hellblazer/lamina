# lamina-8t0 Phase A: the baseline and the learned arm on a full test set at 516 to 3,609 chunks

Declared 2026-12-10, before any scored run of this study. The cost pilot (below) ran first; it scored nothing in the field sizes under test.
Phase B (the competition arms) is not part of this study.

## Tests and arms in plain words

- Exact pick (the bar): the picked chunk is the list's own chunk. For a trained field, it is the chunk the teacher gave that list. A pass needs the Wilson 95% lower bound (a confidence bound) on the exact rate to be at least .95, at each list length and field size.
- n: the number of items in the field. It sets the number of chunks: 516, 1,099, 2,080 and 3,609 at n = 6 to 9. A chunk is a stored code for one ordered list.
- Length 1 to 4: lists of that many items. Length 4 is a random sample of 500 lists at n = 7 to 9 (all 360 at n = 6).
- Superset +1: a miss where the picked chunk codes the list plus one extra item.
- Same items in another order: a miss where the picked chunk codes the same items in a different order.
- base: the structured field with the printed pool and no learning. This is the baseline.
- start: the learned arm's own starting weights, with no learning.
- learn: the field trained at the field size by RDR-099's rule, with weights frozen. This is the learned arm.
- base-sn and learn-sn: the same two fields read through the size-normalized pool (the masking normalizer held at its 205-chunk value). Reference only.
- Continuity rows: the four prefix lists of the earlier hold-out (0; 0 1; 0 1 2; 0 1 2 3), rescored.
- Passes: one training round over every list. A run stops when three checkpoints in a row show no change (the plateau rule).

## Verdict (2d430d4)

Bar: exact pick on every scored list, Wilson lower bound of at least .95 per list length and field size. The structured baseline field (`base`) is scored per draw (see "The structured arms are scored per draw"): every list of one length in a draw has the same outcome, so its five draws are five trials at each length, not thousands. It has no miss in any draw at n = 6 and 7 (five draws cannot reach the bar; 5 of 5 gives a Wilson lower bound of .566), and at n = 8 and 9 it misses at length 3 in 2 of 5 draws (every list of the length, each a superset: a chunk for the list plus one extra item) and at length 1 in 1 of 5 draws (Wilson 95% for the exact rate over draws: .231 to .882 and .376 to .964).
RDR-099's learner, trained at the field size, does not reach the bar: at n = 6 it picks 2,491 of 2,580 exactly and fails at length 3 (6.7% miss); at n = 7, after 6 passes and not settled,
it fails at lengths 2, 3 and 4 and does worse than the baseline. Most of its misses are the same items in another order (886 of 971 at n = 6 and 7); the superset steal is nearly gone, and order confusion replaces it. The cause at n = 6 is the commit rate ("Cause of the order confusion" below): chunks already tagged with a list's order are rewritten in trials of other orders of the same items. The fix is in (lamina-nao, f3d3aab) and the rerun is under "2026-12-12: rerun after the commitment fix" at the end: n = 6 2,580 of 2,580 and n = 7 3,795 of 3,795 exact. Every other learned row here is before the fix.
n = 8 and 9 were not run for the learned arm under the cost rule (stop before runs that would take more than about 8 hours); the override of 2026-12-11 started both runs, which are under way on the learner before that fix (last section). A further n = 7 run to the plateau rule reached pass 18 before a host reboot ended it; its result is under "n = 7 to the plateau" below (2,902 of 3,795 exact).
The full verdict, with the departures and caveats, is under "Verdict" below.

## Question

The KG14-shaped field (`Kg14Params.CHOSEN`: E = 1, F = 10, L = 17.7828, H = 562.341, off-surround reading, step 2^-8) picks the exact list at 205
chunks (no miss in 5 fresh draws at each of four list lengths, 1025 lists, `docs/masking-field/kg14-out-of-sample`). On the lamina-8jf hold-out at n = 6 to 9 items (516 to 3,609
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
files. For the structured arms (`base`, `base-sn` and the continuity rows) the lists of one draw and length are replicas of one trial, not just
dependent ones, and those arms are scored per draw (2026-12-12, below).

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
| `base-sn`, `learn-sn` | the same two fields read through `Kg14Selection.sizeNormalized()` (masking normalizer held at its 205-chunk value) | held at n = 5 | none further | reference only: this is lamina-8jf's CF-N lesion (the size-normalized pool), which is not a Phase B arm and is not adopted; it is here because RDR-099's harness holds this pool at every size |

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
cell whatever the bar says. This is the declared rule for lists. For the structured arms it is applied to draws (2026-12-12, below): five draws
can never reach .95, so a cell of those arms with no miss is "no miss in 5 draws, underpowered" at every length.

## Cost rule

The pilot measures the learner's cost per step and per trial at n = 6 to 9 and the passes it needs at n = 5. If the full learned arm at n = 9
(five draws, in parallel threads) exceeds about 8 hours on one lab-l grant, n = 6 and n = 7 are run in full and the estimates for n = 8 and 9 are
reported, and the study stops there for the owner's decision. The test set is not cut. The untrained arms (`base`, `start`, `base-sn`) are run at
all four sizes.

## Files

`run.sh` (under `lab-remote`), `Kg14ScaleLearned` and `Kg14ScaleLearnedTest` in `src/test/java/com/hellblazer/lamina/cortical/kg14/`. Results are
written per arm and field size as each draw ends: `trials-<arm>-n<N>.tsv`, `train-n<N>-seed<S>.log` (one line per pass), `learned-n<N>-seed<S>.bin`
(frozen weights and tags, for rescoring), `tables.md` (the tables below, regenerated from the trial files by `report`).

## 2026-12-10: n = 7 run to the plateau rule

The owner approved one more run: the n = 7 learned arm on all five draws (seeds 5 to 9) to the declared plateau rule (3 unchanged checkpoints, at
most 100 passes; stopped and reported as a trajectory if it passes 50 passes unsettled). The 6-pass n = 7 result below stays on record unchanged.
The run restarts from pass 0 (the learner is deterministic, and the saved files hold the weights and tags but not the learner's other state, so an
exact continuation was not attempted); passes 1 to 6 are compared with the earlier run's lines as a check. The pass log now also counts, at each
checkpoint, how every list of the field is read (exact, same items in another order, +1 superset, other, no pick). The question is whether order
confusion shrinks with more passes or persists, and whether the winner and the correct chunk learned near-identical templates (cosine of the
item-weight vectors; `confusion` mode of `Kg14ScaleLearned`, output `confusion-n7.md`). Results are added below under "n = 7 to the plateau".

Cap cut, 2026-12-10 (recorded before any result past pass 7 was seen): the 50-pass cap of this run was cut to 20 passes by decision of the owner.
After pass 7 the field-wide reading showed no gain since pass 4 (exact 854 to 885 of 1,099 lists per draw, about 78 to 80%, the same items in
another order the main miss, churn 5 to 11 per pass, trials ending with no winner rising slowly), so the plateau rule was judged unlikely to
fire. The weights after pass 20 are scored. The draws run at different speeds, so a stop file would have stopped the faster draws after pass 20
and the slower ones before it; a watcher copies each draw's weights after every pass (`snap/p<N>-seed<S>.bin`) and the pass-20 copies are scored
(`rescore` mode, the same test set and arms as before). The run process is then stopped.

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
owner's decision (overridden on 2026-12-11; last section).

## Run record

- Untrained arms (`base`, `start`, `base-sn`, and the continuity rows `base-c`, `base-sn-c`): all four sizes, five draws, complete.
- `learn` and `learn-sn` at n = 6: five draws, each settled (5 to 6 passes, `train-n6-seed*.log`).
- `learn` and `learn-sn` at n = 7: five draws, each stopped after pass 6 and not settled. This departs from the declared rule (plateau of three
  quiet checkpoints, at most 100 passes). The first run of n = 7 ran to pass 6 with churn 6 to 11 per pass (the count of chunks whose committed
  identity changed) and no sign of reaching three quiet checkpoints; it was stopped to bound the cost, and the run was repeated with a stop file
  that keeps the last pass's weights (identical pass-1 to pass-6 lines, the learner is deterministic). The n = 7 learned numbers below are the
  weights after 6 passes. Whether more passes would raise them was measured afterwards (see "n = 7 to the plateau": pass 18 is no better); the miss rate was still falling slowly (pass 6: 1,077 to 1,082
  chunks committed out of 1,099, 170 to 210 trials per pass ending with no winner).
- Run on qwent (lab-m grant, `nxtest@qwent-test`); the first attempt on lab-l was not placed within 12 minutes because two other agents held lab-l.

## 2026-12-12: the structured arms are scored per draw

The structured field (`Kg14Fixture.field`: eq 8 with one Dirichlet r vector per list size, one chunk for every ordered list of 1 to 4 items over
n items) and the working memory are unchanged by relabeling the items. A relabeling maps any list to any other list of the same length, and the
field to itself. So within one draw every list of one length has the same outcome, the same class at the same step, and the lists are replicas
of one trial. The first version of this record pooled them as independent lists; that was an evaluation defect, found in the kg14 audit
(lamina-mi8).

- Observed: at n = 8, seed 6, six different 3-item lists (0 1 2; 5 2 7; 7 6 0; 3 4 1; 6 0 5; 2 7 4) are each taken by a chunk of the list plus
  one item at step 2177, and three different 1-item lists are each exact at step 2598. `Kg14DrawOutcomesTest.everyListOfOneLengthInADrawHasTheSameOutcome`
  pins this.
- Recorded: the 16,308 trial rows of `base` hold 80 cells (n, seed, length) and none has two outcomes; the same for `base-sn`, `base-c` and `base-sn-c`
  (`tables.md` states it under each table). The `start` arm, whose weights are per chunk, has two outcomes in every one of its 80 cells, and `learn` is
  trained per chunk: those arms are scored as lists, as before.
- Scoring: `Kg14DrawOutcomes` takes the draw at one length as the unit and reports a Wilson interval over draws; `Kg14ScaleLearned report` uses it for
  `base`, `base-sn`, `base-c` and `base-sn-c` and is unchanged for `start`, `learn` and `learn-sn` (their sections of `tables.md` are byte for byte
  those of the committed `tables.md`, checked by diff). Five draws can show a miss and cannot show a pass: 5 of 5 gives a lower bound of .566, and 73 draws all exact are the fewest
  that reach .95.
- Effect on this record: the `base` rows of 2026-12-10 counted 16,300 lists where there are 80 draw-level cells; no result of a draw changed, and
  the draws that fail are the same draws. What changed is how much they say:

| row (n, length) | list-pooled, 2026-12-10 | per draw, 2026-12-12 |
|---|---|---|
| n 7, length 3 | 1,050 of 1,050 exact, miss rate [0, .0036], PASS | 5 of 5 draws exact, Wilson [.566, 1.000], no miss in 5 draws, underpowered |
| n 6 and 7, all lists | 2,580 of 2,580 and 3,795 of 3,795, PASS | 5 of 5 draws exact at every length, [.566, 1.000], underpowered |
| n 8, length 3 | 1,008 of 1,680 exact, 40.0% miss [.377, .424], FAIL | 3 of 5 draws exact, .600 [.231, .882], FAIL (draws 6 and 8) |
| n 9, length 3 | 1,512 of 2,520 exact, 40.0% miss [.381, .419], FAIL | 3 of 5 draws exact, .600 [.231, .882], FAIL (draws 6 and 8) |
| n 8, length 1 | 32 of 40 exact, 20.0% miss [.105, .348], FAIL | 4 of 5 draws exact, .800 [.376, .964], FAIL (draw 9) |
| n 9, length 1 | 36 of 45 exact, 20.0% miss [.109, .338], FAIL | 4 of 5 draws exact, .800 [.376, .964], FAIL (draw 9) |
| n 8 and 9, all lists | 3,820 of 4,500 and 4,408 of 5,425, FAIL | 2 of 5 draws exact at every length, .400 [.118, .769], FAIL (3 of 5 draws miss at some length) |
| n 8 and 9, lengths 2 and 4 | exact, PASS | 5 of 5 draws exact, [.566, 1.000], underpowered |

The old hold-out and the continuity rows (seeds 0 to 4 and 5 to 9, four prefix lists, one list per length and draw) were already draw-level: their
counts (71 of 80, 74 of 80, CF-N 80 of 80 on both) stand. `base-sn` (CF-N): 5 of 5 draws exact at every length and size.

## Results

Wilson 95% over lists pooled across the five draws (a convention; see Test set). `tables.md` has every arm, the per-draw counts and the miss classes;
the trial files in `results/` have every list.

### Baseline: the structured field, no learning (`base`, printed pool), scored per draw

Wilson 95% over the five draws (seeds 5 to 9), one trial per draw and length; "lists" is the number of lists those draws hold, for the record.
Misses are all +1 supersets. `tables.md` has the same tables for every structured arm.

| n, length | draws | draws all exact | draws all missed | draws mixed | exact rate over draws, Wilson 95% | lists in those draws | bar (Wilson lower of exact over draws >= .95) |
|---|---|---|---|---|---|---|---|
| n 6, length 1 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 30 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 6, length 2 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 150 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 6, length 3 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 600 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 6, length 4 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 1800 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 7, length 1 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 35 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 7, length 2 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 210 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 7, length 3 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 1050 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 7, length 4 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 2500 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 8, length 1 | 5 | 4 | 1 | 0 | 0.800 [0.376, 0.964] | 40 | FAIL (1 of 5 draws miss) |
| n 8, length 2 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 280 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 8, length 3 | 5 | 3 | 2 | 0 | 0.600 [0.231, 0.882] | 1680 | FAIL (2 of 5 draws miss) |
| n 8, length 4 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 2500 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 9, length 1 | 5 | 4 | 1 | 0 | 0.800 [0.376, 0.964] | 45 | FAIL (1 of 5 draws miss) |
| n 9, length 2 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 360 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 9, length 3 | 5 | 3 | 2 | 0 | 0.600 [0.231, 0.882] | 2520 | FAIL (2 of 5 draws miss) |
| n 9, length 4 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 2500 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |

Per field size, every length at once:

| n | draws | draws with every list exact | draws with a miss | exact rate over draws, Wilson 95% | bar (Wilson lower of exact over draws >= .95) |
|---|---|---|---|---|---|
| n 6 | 5 | 5 | 0 | 1.000 [0.566, 1.000] | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 7 | 5 | 5 | 0 | 1.000 [0.566, 1.000] | no miss in 5 draws, underpowered (all exact gives lower 0.566) |
| n 8 | 5 | 2 | 3 | 0.400 [0.118, 0.769] | FAIL (3 of 5 draws miss) |
| n 9 | 5 | 2 | 3 | 0.400 [0.118, 0.769] | FAIL (3 of 5 draws miss) |

Outcome of each draw at each length (the number of lists in brackets; every list of a draw and length has the outcome shown):

| n, seed | length 1 | length 2 | length 3 | length 4 |
|---|---|---|---|---|
| 6, seed 5 | exact (6) | exact (30) | exact (120) | exact (360) |
| 6, seed 6 | exact (6) | exact (30) | exact (120) | exact (360) |
| 6, seed 7 | exact (6) | exact (30) | exact (120) | exact (360) |
| 6, seed 8 | exact (6) | exact (30) | exact (120) | exact (360) |
| 6, seed 9 | exact (6) | exact (30) | exact (120) | exact (360) |
| 7, seed 5 | exact (7) | exact (42) | exact (210) | exact (500) |
| 7, seed 6 | exact (7) | exact (42) | exact (210) | exact (500) |
| 7, seed 7 | exact (7) | exact (42) | exact (210) | exact (500) |
| 7, seed 8 | exact (7) | exact (42) | exact (210) | exact (500) |
| 7, seed 9 | exact (7) | exact (42) | exact (210) | exact (500) |
| 8, seed 5 | exact (8) | exact (56) | exact (336) | exact (500) |
| 8, seed 6 | exact (8) | exact (56) | SUPER1 (336) | exact (500) |
| 8, seed 7 | exact (8) | exact (56) | exact (336) | exact (500) |
| 8, seed 8 | exact (8) | exact (56) | SUPER1 (336) | exact (500) |
| 8, seed 9 | SUPER1 (8) | exact (56) | exact (336) | exact (500) |
| 9, seed 5 | exact (9) | exact (72) | exact (504) | exact (500) |
| 9, seed 6 | exact (9) | exact (72) | SUPER1 (504) | exact (500) |
| 9, seed 7 | exact (9) | exact (72) | exact (504) | exact (500) |
| 9, seed 8 | exact (9) | exact (72) | SUPER1 (504) | exact (500) |
| 9, seed 9 | SUPER1 (9) | exact (72) | exact (504) | exact (500) |

No draw and length has two outcomes (80 cells, 16,300 lists). Lengths 2 and 4 are exact in every draw. Length 4 has no one-longer chunk to steal.

The old hold-out's draws (seeds 0 to 4) with the four prefix lists: `base` gives 71 of 80 (9 misses at n = 6 to 9: 1, 2, 2, 4; all superset +1), the
number lamina-8jf reported, with one list per length and draw. On the new draws (seeds 5 to 9) the same four lists give 74 of 80 (0, 0, 3, 3 misses),
which are the draw-level cells above. The CF-N pool (the size-normalized pool) gives 80 of 80 on both sets.

### Baseline: no one H spans 64 to 3,609 chunks (audit, 2026-12-12)

The audit that found the symmetry also asked whether a different gain H would make the structured field exact at every size, with E = 1, F = 10 and
L = 17.7828 as chosen. It does not. The probe (`audit/HorizonProbe.java.txt`; outputs `audit/hwindow.out`, `audit/hwindow-extra.out`,
`audit/horizon200.out`) scales H = 562.341 by a multiplier, reads the pick rule with the horizon lifted from t = 30 to t = 200, and scores the four
prefix lists in the five draws of seeds 5 to 9 at n = 4 to 9 (20 trials a size, one list per length and draw). The H = 1x row is the base arm of this
README. "Fails" counts the 20 trials that miss or do not pick by t = 200.

| H multiplier | 64 chunks (n 4) | 205 (n 5) | 516 (n 6) | 1,099 (n 7) | 2,080 (n 8) | 3,609 (n 9) |
|---|---|---|---|---|---|---|
| 1.00 | 0 | 0 | 0 | 0 | 3 | 3 |
| 1.19 | 0 | 0 | 0 | 0 | 3 | 3 |
| 1.30 | 20, no pick (c at most .16) | not run | not run | not run | not run | not run |
| 1.41 | 20, no pick (c at most .10) | 0 | 0 | 0 | 0 | 2 |
| 1.50 | 20, no pick | 0 | 0 | 0 | 0 | 2 |
| 1.60 to 1.80 | 20, no pick | 0 | 0 | 0 | 0 | 1 (draw 6, length 3, at each) |
| 1.90 | not run | not run | not run | not run | not run | 0 |
| 2.00 | 20, no pick | 0 | 0 | 0 | 0 | 0 |
| 4.00 | 20, no pick | 10, no pick | 0 | 0 | 0 | 0 |
| 5.66 and 8.00 | 20, no pick | 20, no pick | 0 | 0 | 0 | 0 |

At 64 chunks the field picks only for H up to about 1.19x (every trial picks at t = 17 to 29); at 1.30x and above it settles below the .2 threshold and no
pick comes by t = 200. At 3,609 chunks the +1 steals persist until H is about 1.9x (one failing trial at 1.8x, none at 1.9x). The two windows do not
overlap: no single H is exact at both ends. Multipliers between those listed were not run, so "about 1.19x" and "about 1.9x" are the last point
that picks at 64 chunks and the first clean point at 3,609, not fitted edges. In the same audit the printed masking normalizer, summed over every chunk,
grew 14 times from 205 to 3,609 chunks (it needs a gain that grows about twofold, not 14 times); the size-normalized pool (A) holds it at its 205-chunk
value and is exact at 3,609. The result is a property of the calibrated gains under the printed pool, from five draws scored per draw like the rows above.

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

- Baseline, n = 6 and 7: no miss in any of 5 draws at any length (every list exact: 2,580 of 2,580 and 3,795 of 3,795, which are 5 draws a size). Five
  draws cannot reach the bar at any length (5 of 5 gives a Wilson lower bound of .566). Baseline, n = 8 and 9: fails at length 3 in 2 of 5 draws (draws
  6 and 8 lose every length-3 list, each a +1 superset) and at length 1 in 1 of 5 (draw 9), exact at lengths 2 and 4 in all five. The 40% and 20% of
  lists of the first version of this verdict are those draw shares, counted over replicas.
  The 71 of 80 on the old hold-out understated the n = 6 and 7 behaviour on new draws and matched n = 8 and 9 only in part (74 of 80).
- Learned arm, n = 6: fails at length 3 (6.7% miss), passes at lengths 2 and 4, overall 2,491 of 2,580 (Wilson lower bound for exact: .958).
  No superset steals.
- Learned arm, n = 7 (6 passes, not settled): fails at lengths 2, 3, 4 (7.6%, 41.8%, 17.1%). It is worse than the baseline at the same size.
- Learned arm, n = 8 and 9: not in this verdict; started 2026-12-11 and under way (last section).

RDR-099's learner does not reach the bar at 516 chunks and does worse at 1,099 within the passes it was given. About one trial in six at n = 7
(170 to 210 of 1,099 per pass) still ends with no winner at pass 6, and churn (the count of chunks whose committed identity changed) was 6 to 11 per pass, so the plateau rule that stopped it at n = 5
after four passes has not been met. The cause found at n = 6 is the commit rate (see "Cause of the order confusion" below). Whether it is also the cause at n = 7, and how much of the n = 7 failure
(too few passes, the horizon of 300, the printed pool) is separate from it, is not tested.

## Departures and caveats

- Printed pool for the learned arm (RDR-099 holds the 205-chunk pool); `learn-sn` reads the same weights both ways.
- n = 7 trained 6 passes instead of to a plateau.
- Seeds 5 to 9 were used for every size, so the draws share seeds across sizes but not weights.
- Length 4 at n = 7 to 9 is a sample of 500 of 840, 1,680, 3,024 lists, the same sample for every arm in a draw.
- The Wilson intervals of `start`, `learn` and `learn-sn` pool lists that share a field; they are narrower than the draw-to-draw spread supports. The structured arms are scored per draw, with five draws a cell.
- Main code was not changed. Test-side files only: `Kg14ScaleLearned`, `Kg14ScaleLearnedTest`.

## n = 7 to the plateau

A host reboot ended the run before the 20-pass cap. The draws had reached pass 18 (seed 6), 19 (seeds 5, 7, 9) and 20 (seed 8). Pass 18, the last
pass all five draws reached, is the pass of record; the later passes are the check beside it. The plateau rule (churn 0 at three consecutive
checkpoints) did not fire in any draw: churn at pass 18 was 1, 1, 1, 2, 9 (seeds 5 to 9) and was never 0. The run restarted from pass 0 after the
6-pass run (passes 1 to 6 are identical to it); the weights were scored from the per-pass copies (`rescore` mode), `run-n7-plateau.sh`, files in
`results-n7-plateau/` (`p18/` for the record, `last/` for the check, `in/` for the weights and full logs).

### Scored table, pass 18 (`learn`, printed pool; test set as declared)

| n, length | lists | exact | misses | miss rate, Wilson 95% | bar |
|---|---|---|---|---|---|
| n 7, length 1 | 35 | 35 | 0 | 0.0000 [0.0000, 0.0989] | no miss, underpowered |
| n 7, length 2 | 210 | 204 | 6 | 0.0286 [0.0132, 0.0609] | FAIL |
| n 7, length 3 | 1050 | 603 | 447 | 0.4257 [0.3961, 0.4558] | FAIL |
| n 7, length 4 | 2500 | 2060 | 440 | 0.1760 [0.1616, 0.1914] | FAIL |
| n 7, all scored lists | 3795 | 2902 | 893 | 0.2353 [0.2221, 0.2491] | FAIL |

Prefix lists: 15 of 20 exact. Miss classes over the 893 misses: same items in another order 827, +1 superset 56, other 10. Per draw, exact at
length 3: 109, 119, 130, 126, 119 of 210; at length 4: 415, 403, 418, 417, 407 of 500.

Against the 6-pass result (2,913 of 3,795; length 2 194, length 3 611, length 4 2,073): 12 passes more moved the total by 11 lists in the wrong
direction, and length 2 improved from 194 to 204. Read through the held 205-chunk pool (`learn-sn`) the same weights give 2,914 of 3,795, with no
+1 supersets (881 same-order-other misses).

Check, each draw at its last saved pass (seed 8 at 20, seeds 5, 7, 9 at 19, seed 6 at 18): 2,899 of 3,795 exact (length 2: 205, length 3: 602,
length 4: 2,057), same items in another order 831, +1 superset 55, other 10. Nothing moved beyond 3 lists in the total.

### Per-pass series (all five draws summed; every list of the field, 5 x 1,099 = 5,495, clean winner against the committed tags)

| pass | no-winner trials | churn | exact | same items, other order | +1 superset | other |
|---|---|---|---|---|---|---|
| 1 | 288 | 4140 | 4342 | 1037 | 29 | 87 |
| 2 | 807 | 583 | 4169 | 1231 | 55 | 40 |
| 3 | 873 | 139 | 4254 | 1153 | 59 | 29 |
| 4 | 900 | 77 | 4299 | 1113 | 61 | 22 |
| 5 | 929 | 45 | 4316 | 1096 | 63 | 20 |
| 6 | 969 | 39 | 4311 | 1100 | 61 | 23 |
| 7 | 991 | 30 | 4312 | 1102 | 62 | 19 |
| 8 | 1044 | 22 | 4315 | 1100 | 62 | 18 |
| 9 | 1065 | 24 | 4319 | 1099 | 59 | 18 |
| 10 | 1085 | 25 | 4310 | 1110 | 59 | 16 |
| 11 | 1132 | 21 | 4307 | 1116 | 57 | 15 |
| 12 | 1193 | 14 | 4305 | 1119 | 58 | 13 |
| 13 | 1268 | 13 | 4303 | 1123 | 57 | 12 |
| 14 | 1313 | 20 | 4302 | 1125 | 57 | 11 |
| 15 | 1384 | 19 | 4299 | 1126 | 56 | 14 |
| 16 | 1376 | 20 | 4292 | 1135 | 55 | 13 |
| 17 | 1371 | 14 | 4289 | 1141 | 55 | 10 |
| 18 | 1376 | 14 | 4288 | 1141 | 56 | 10 |

The per-draw tables are in `results-n7-plateau/p18/confusion-n7.md`. Churn falls from about 830 per draw to 1 to 9 and stays above 0. Exact
recall peaks at pass 9 (4,319 of 5,495, 78.6%) and drifts down to 4,288 (78.0%). Order confusion does not shrink: 1,100 at pass 4 to 8, 1,141 at
pass 18, with the +1 superset steal and other-set misses falling slightly instead. The number of trials that end with no winner keeps growing,
from 288 at pass 1 to about 1,376 (275 per draw, one trial in four).

### Order confusion and the templates (pass 18)

Of 1,099 lists per draw, 41 to 47 have no chunk committed to them and 26 to 36 have two or more. Of the 828 order-confused misses in the scored
set, 159 are lists with no committed chunk and 669 are lists that have one while the pick is another chunk
with the same items in another order.

For the 669, the cosine between the item-weight templates of the winner and of the chunk committed to the presented list is median .9968 (min
.9780, mean .9956). The same pairs at the calibrated start: median .9912 (min .9018). For comparison, resolved lists against the chunk committed
to another order of the same items: median .9785 (n = 2,861), learned, and .9805 at the start. So the confused pairs started closer than the
resolved ones and learning moved them closer still: the two chunks hold near-identical templates, and the order information left in the weights is
small: 1 minus the cosine is about .003. The learner does not separate them; the pass-to-pass tables show it is not on the way to doing so.

### Cause of the order confusion

The weights of the learned field are not short of order in a way the readout cannot use. In 62 of 79 (n = 6) and 433 of 640 (n = 7) confused misses the chunk committed to
the presented list holds a template that is not ordered like the list, and in 67 of 79 and 611 of 640 the winner has the higher static bottom-up input. The structured field resolves order with
smaller bottom-up margins than the instar fixed point does, so the working memory's shallow gradient is not what fails.

At n = 6 the cause is the commit rate. `Commitment` charges a chunk's commitment k toward 1 at the rate gamma f(c), with gamma = 1 chosen for a winner whose f(c) is near .9; the winner's f(c) is about .5
(c about .73), so k is about .92 when the chunk's identity tag is set, and a tagged chunk keeps fast-committing at alpha A (1 - k), about 80 times alpha. In a trial of another
order of the same items it is strongly active and its template is rewritten toward that order. On seed 5 at n = 6 (printed pool, 516 chunks), pass 1 leaves 477 of 504
multi-item chunks ordered like their tag and 491 of 516 exact picks (483 of 508 and 495 after pass 2 and again after pass 3), with 27 chunks scrambled in pass 1 by trials of their own item set's other orders. With gamma 3, k is .999 or more
for 498 of 505 chunks at tag time, no chunk is scrambled, and the three passes leave 493, 494 and 495 of 505, 507 and 508 chunks ordered and 504, 504 and 505 exact picks. Twelve chunks are
still misordered at tag time with gamma 3; that is not explained. The tag (discrete) and the commitment (continuous) disagree, and the fix, in progress in `cortical/match`, makes them agree. The rerun after the fix is in the 2026-12-12 section at the end of this file; the rows and the cosines above describe the learner before it.

## 2026-12-11: n = 8 and n = 9, learned arm, declared before any run

The cost rule above (stop before runs of more than about 8 hours) is overridden for these two runs, by decision on 2026-12-11. The learned arm
(`learn` and `learn-sn`) is run at n = 8 (2,080 chunks) and n = 9 (3,609 chunks), the same way n = 6 and 7 were.

Unchanged: RDR-099's `resetfastwm` with the printed pool, the start draws and trial order (seeds 5 to 9), the test set (every list of length 1
to 3, 500 sampled lists of length 4, the four prefix lists), the pick rule, the exact-by-committed-identity rule, the bar (Wilson 95% lower
bound of at least .95 per list length and field size), the plateau rule (3 unchanged checkpoints in a row) and the miss classes. The cap is
20 passes, as for the n = 7 plateau run; each draw trains to the plateau rule or to pass 20, whichever comes first, and the weights of its last
pass are scored. A draw that settles before pass 20 is scored at its plateau; the pass count of every draw is recorded. The untrained arms at
n = 8 and 9 are already on record (`base`, `start`, `base-sn` above) and are not run again.

One change to the harness, test-side only (`Kg14ScaleLearned`, `Kg14ScaleLearnedTest`): after every pass each draw writes a checkpoint of
everything the learner carries from one trial to the next (the instar weights as the pair hi and lo of the compensated add, the commitments,
the committed identities, the count of quiet checkpoints), and a rerun of the same command continues from it. The n = 7 run lost its last
passes to a host reboot and could not be continued, because the saved files held the frozen weights and tags but not that state. A test pins
that a run continued from the checkpoint of pass 1 or 2 equals the run that was not stopped bit for bit (weights, compensation, commitments,
tags, every later pass line), and that the driver's files are the same after a cut and a resume. A reboot costs at most the pass in progress.
A resume is recorded in the run record below with its date and the pass it continued from; a run is not restarted from pass 0.

Cost, from the n = 7 run (five draws in parallel, qwent lab-m, contended): 18 passes took 5.4 to 6.0 hours per draw, 20 passes about 6.6 hours.
Scaled by the square of the chunk count (x3.6 at n = 8, x10.8 at n = 9) that is about 24 hours for n = 8 and 70 hours for n = 9 to the 20-pass
cap, so the estimates in the cost pilot above (5 and 15 hours per six passes) are floors, and a plateau before pass 20 would shorten both. The
two runs are separate `lab-remote` grants (`lab-m`, one per field size, from two checkouts of the same commit), started with
`run-remote.sh` and `run-learn-plateau.sh`; outputs are copied to `results-n8-plateau/` and `results-n9-plateau/`.

Expectation, written before any result: the learned arm fails the bar at lengths 2 to 4 at both sizes, with the same items in another order as
the main miss, as at n = 6 and 7, and the exact rate falls with the field size (n = 7: 2,902 of 3,795 at pass 18). A pass at length 3 or 4 at
n = 8 or 9, or an exact rate above n = 7's, would contradict that.

## 2026-12-12: rerun after the commitment fix

The learner of lamina-nao, lamina-ym2 and lamina-j3c (f3d3aab): a tag completes the chunk's commitment (k = 1) and a chunk without a tag holds none (k returns to 0 at the end of the trial that reset it); each identity reset gate is charged by its own chunk's mismatch; alpha is the printed .001 with fast commit's rate alpha A held at 1000 (A = 1e6), `Kg14ScaleLearned.ALPHA` and `FAST`. Nothing else changed: the pool, the horizon, the eligibility rule, the plateau rule and the scoring are those of the runs above. Run: `run.sh lamina-nao-n6 learn 6 5,6,7,8,9` (qwent, `lab-s`, heap 3 GB) and `run.sh lamina-nao-n7 learn 7 5,6,7,8,9` (chas, `lab-m`). The host files read rev c19c303 because the code was a worktree at that revision with the edits of f3d3aab. Files: `results-lamina-nao/` (the per-draw training logs, the scored lines, the per-trial tables, the hosts).

| field size | before: learned arm, scored lists exact | after |
|---|---|---|
| n = 6, five draws | 2,491 of 2,580 (96.5%), length 3 fails at 6.7% miss; field-wide not read | 2,580 of 2,580; all 516 lists of the field read exact on each draw |
| n = 7, five draws | 2,913 of 3,795 after 6 passes (2,902 at pass 18); 78 to 80% of the field's 1,099 lists exact | 3,795 of 3,795; all 1,099 lists of the field read exact on each draw |

Each draw settled by the plateau rule in 4 passes at both sizes (n = 6: 803 s for seed 5 on the 2-core grant; n = 7: 2,347 s). At every pass of every draw the field-wide reading was all exact, with 0 of the same items in another order, 0 supersets and 0 with no pick. Pass 1 at n = 7 had 3,197 to 3,403 resets in 798 to 916 trials against 3,180 to 3,371 before; passes 2 to 4 have 1,092 resets in 1,092 trials. The size-normalized reading (`learn-sn`) is also exact on every scored list at both sizes. The bar (the Wilson lower bound of the exact rate at least .95, per length and size) holds at every length: the pooled lower bound of the exact rate is .9985 at 2,580 of 2,580 and .9990 at 3,795 of 3,795.

What changed the result. At n = 7 seed 5, pass 1, a probe on the same learner before the withdrawal found 29 tagged chunks whose template was in another order than the list they hold, and 1,062 of 1,099 lists exact. For all 29, k was .99 or more before the trial that tagged them (mean .9945), against a mean of .118 for the 1,063 that were ordered. Such a chunk had been reset in two or more earlier trials of other orders of its set: each reset trial charged k to about .92 while the chunk led, and the next one to .99. With k near 1 fast commit was over before the trial that tagged it, so the template stayed what the first lost trial had written. With k returned to 0 for every chunk without a tag: 0 chunks misordered at tag time and 1,099 of 1,099 exact (the run above). At n = 6 seed 5 the completion alone (k = 1 at the tag) is not visible in the result: the gate correction already shuts a mismatching co-active sibling by its own mismatch, and with it the 516-chunk field was 516 of 516 with or without the completion. At gamma 3, alpha 1.0, A = 1000, n = 6 seed 5, pass 1, the same probe read 13 chunks misordered at tag time and 509 of 516 lists exact before the withdrawal, and 0 and 516 of 516 after it.

Not run: n = 8 and n = 9 on this learner (the two runs of the section above use the learner before the fix); the gamma sweep (gamma 1 is kept: at gamma 1 the tag, not the rate, sets k at tag time); the n = 4 field: at seeds 1, 2, 5, 6 and 7 one or two chunks of the 4-item sets never cross the selection level in 300 time units and their lists get no winner, with the original learner as well (two untagged at seed 5 before the fixes, one after). It does not appear at n = 5 to 7 in these runs.

## 2026-12-12: audit of the learner's gate charge and the normaliser

Gate charge. `MatchReset.step` charges every active chunk's reset gate, dR_j/dt = kappa a h(c_j)(1 - R_j) (`MatchReset.java:265`), in proportion to that chunk's own signal, not only the chunk that read out the failed template. At exponent 2 this shuts uncommitted siblings of the presented item set: on seed 5 at n = 6 with calibrated start, alpha 1, A 1000, identity and working-memory rule, 77 collateral gates fell above .01 in 59 trials of pass 1, and the plateau sat near 181 unique picks. Charging only the winner's gate at exponent 2 passes (205 unique in pass 1, 367 resets, against 427 resets for the recorded exponent 8). At exponent 8 the collateral count is about 1 per pass, and about 60 shut chunks per pass remain beyond the winner's own. So exponent 8 compensates for the nonspecific charge; it is not a separately tuned value. The item-set rule is not a compensation for it: with the rule off, exponent 8 charged nonspecifically and winner-specifically give the same run in counts. Probes: LearnArmProbe, CollateralProbe and a shadow `MatchReset` in the audit's scratch tree (2026-12-12). A reset-gate fix (charge the template's reader only) is not made here.

Correction (2026-12-12, after f3d3aab): the paragraph above describes the arousal form of `MatchReset.step`, which only the non-identity path still uses. The cite above was `MatchReset.java:217-218`, which is Javadoc at HEAD; the arousal line is `MatchReset.java:265`. Since commit f3d3aab (2026-12-12 01:46, lamina-nao and lamina-ym2), the identity match charges each gate by its own chunk's mismatch: `gate[j] = rj + g * tags.mismatch(j) * signal(cj) * (1f - rj) - dt * p.lambda() * rj` at `MatchReset.java:250`, with g = dt kappa psi s. `SearchLearner.java:139` passes the tags, so the learned arm runs that branch. The statement that a reset-gate fix is not made here is therefore out of date: the per-chunk charge is the fix. This section does not say whether its probes ran the identity branch, so read its exponent counts as the pre-f3d3aab charge until they are rerun. Open point, not reconciled here: RDR-099 describes exponent 2 shutting "committed siblings" (3,080 gates above .01 a pass at 205 chunks), while the 77-gate count above is on uncommitted chunks of the presented item set. These are different measurements, and this record does not settle which applies.

Normaliser growth. The sum in KG14 eq 6 runs over every chunk, so the normaliser D_J grows with the chunk count. Between n = 5 and n = 9 it grows 14.1 times for a 3-item J (2,232 to 31,500 over all chunks; 13.3 times over chunks that share an item). Only the chunks that contain J, the race's candidates, grow 2.8 times (840 to 2,376). The circuit's masking numerator and denominator match a dense double oracle of eq 6 to 5e-7 at n 5 and 9, and the rows of W sum to 1. Doubling the H gain cures seeds 5 to 9 at n = 8 and 9: the numerator grows with the denominator, so a 14-fold normaliser needs only about 2 times in H. With the chosen E, F and L no single H spans n = 4 to n = 9 on seeds 5 to 9: at n = 4 the field picks only for H up to about 1.19 times the setting, and at n = 9 it needs at least about 1.9 times. That is a property of the calibrated gains, not of the code. A horizon probe run to t = 200 refutes T_END = 30 as the bound on these cases (`HorizonProbe`, the audit's scratch output horizon200.out).

Evaluation. Per draw the field is symmetric under item relabelling, so every list of one length has the same outcome in a draw. The per-list counts of the scale study therefore carry five independent draws, not one count per list. The Wilson intervals above over lists are wider than their draws support; the draw-level intervals are the ones to read.

## 2027-01-01: the lists with no winner at n = 4 run out of time

Lists that get no winner at n = 4 (seeds 1, 2, 5, 6 and 7, "Not run" above; lamina-e73) are cut off by the trial's horizon of 300 time units, which is an engineering constant and not a number of the paper. `Kg14NoWinnerTrace` ran pass 1 on the five draws at a horizon of 300 and at 600. At 300 it gives the recorded misses, one per draw and two at seed 6. At 600 every trial has a winner.

| Seed | Lists with no winner at 300 | When they cross at 600 | Lists the frozen field reads exact, at 300 and at 600 |
| --- | --- | --- | --- |
| 5 | 1 | 312.5 | 63 and 64 of 64 |
| 1 | 1 | 312.6 | 63 and 64 of 64 |
| 2 | 1 | 339.6 | 63 and 64 of 64 |
| 6 | 2 | 370.3 and 508.3 | 62 and 64 of 64 |
| 7 | 1 | 315.8 | 63 and 64 of 64 |

The time goes into the search. The four items have 24 orders and the field has 24 chunks for them, so the last lists to be presented find most of those chunks tagged to other orders. Each tagged chunk that leads has to climb before the teacher's mismatch resets it, and the next one starts climbing only then. In the seed 5 trial, 11 tagged chunks are reset one after another, the first at t = 14.8 and the rest 23 to 35 units apart, each at an activity near .081; the first untagged chunk then crosses at 312.5. It was eligible throughout and its gate was never charged.

The prediction written before the run was different: that tagged chunks which never get reset hold the untagged one down for good. The trace refutes it. Nothing in the equations, the start weights or the selection level is at fault in these trials.

What the run does not show: a horizon that is always long enough. 600 covers these five draws after one pass, with the latest crossing at 508. A list that had to pass over all 23 other chunks would need more at the spacing seen here. The record is `results/no-winner-n4.txt`.

The horizon of this harness (`Kg14ScaleLearned.HORIZON`) is now 900, which leaves about 35 units, the longest spacing seen in the traced trial, for each of 23 tagged chunks. All five draws settle with 64 of 64 chunks committed and 64 of 64 lists read exact, and `Kg14ScaleLearnedTest` pins that. A trial that finds a winner ends five units after the crossing whatever the horizon is, so the runs recorded above at 300 change only in trials that had no winner.
The other studies keep their own horizon of 300.
