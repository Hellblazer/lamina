# lamina-63u: eligibility by item set (engineered, supervised), reset plus fast commit, from the calibrated start

Seeds 5, 6, 7. Same declared bar, same scoring (frozen weights, no teacher, no search, `Kg14CapabilityLearned.score`), same plateau rule (3 unchanged checkpoints, at most 100 passes), same no-worse-than-start noise rule as `../README.md`.
Arm `resetfastset` of `Kg14CapabilityCalibrated`: `MatchKind.IDENTITY`, fast commit A = 1000, horizon 300, instar eq 12 at alpha 1.0 (1,000 times the printed rate; with A = 1000 an uncommitted chunk learns at about 1e6 times the printed rate until it commits), sizeNormalized, calibrated start (KG14 eq 8, per chunk, a reading of the print), plus the rule below. Supervised: the teacher's identity drives the reset.
Files: `seed5/`, `seeds6-7/` (scores, trajectory, resets per pass, per-chunk and per-list diagnostic of the end state, assignments, `summary.txt`, `host.txt`).

## Result

Bar MET on seeds 5, 6 and 7, every line. Each run settled in 4 passes with recognized 205/205 (Wilson [.982, 1.000]), order 500/500, no chunk holding more than one list.

| seed | field | recognized | order | noise 10% | noise 20% | noise 30% |
|---|---|---|---|---|---|---|
| 5 | structured | 205/205 [.982, 1] | 1.000 [.992, 1] | 1.000 [.994, 1] | .972 [.955, .982] | .830 [.798, .858] |
| 5 | calibrated start | 39/205 = .190 [.142, .249] | .850 [.816, .879] | .923 [.899, .942] | .835 [.803, .863] | .763 [.728, .796] |
| 5 | learned | 205/205 = 1.000 [.982, 1] | 1.000 [.992, 1] | 1.000 [.994, 1] | .968 [.951, .980] | .828 [.796, .856] |
| 6 | structured | 205/205 | 1.000 | 1.000 | .970 [.953, .981] | .817 [.784, .846] |
| 6 | calibrated start | 37/205 = .180 [.134, .239] | .856 [.823, .884] | .927 | .862 [.832, .887] | .748 [.712, .781] |
| 6 | learned | 205/205 = 1.000 [.982, 1] | 1.000 [.992, 1] | 1.000 | .972 [.955, .982] | .830 [.798, .858] |
| 7 | structured | 205/205 | 1.000 | 1.000 | .973 [.957, .984] | .832 [.800, .859] |
| 7 | calibrated start | 42/205 = .205 [.155, .265] | .878 [.846, .904] | .925 | .867 [.837, .892] | .765 [.729, .797] |
| 7 | learned | 205/205 = 1.000 [.982, 1] | 1.000 [.992, 1] | 1.000 | .972 [.955, .982] | .827 [.794, .855] |

Bar lines, each seed: recognized >= .99 with lower >= .95 pass (lower .982); order >= .99 pass (1.000); noise 20 within 3 points of structured pass (.968, .972, .972 against .942, .940, .943); noise 30 within 5 points pass (.828, .830, .827 against .780, .767, .782);
noise 20 and 30 not below the start by more than its half-width pass (the learned values are above the start's in every seed).

Training, seed 5: resets per pass 426, 4, 0, 0; resets on 4-3-2-1 per pass 12, 0, 0, 0 (print: 7, 3, 1, 1, 1, none); credit (trial winner equals the unaided winner) 1.000 (seeds 6 and 7: .998 and 1.000); 205 chunks committed; no list is held by two chunks, none by none.
End state, all three seeds: 205 of 205 tagged chunks match their tag in size and item set (the diagnostic's table is diagonal: 5, 20, 60, 120), cosine to the tag's exact template median 1.0000 min 1.0000 (L1 max .0019, .0026, .0016), every tagged chunk wins its own list unaided, 0 captors.

## The diagnostic that led here

`../diagnostic/`: with reset plus fast commit and no rule, 7 of 201 tagged chunks hold a shorter list than their own size (5 four-item chunks hold 3-item lists, one 3-item chunk a 2-item list, one 2-item chunk a 1-item list); they are 7 of the 9 captors and win 82 lists, including all 72 whose tagged chunk loses.

## The printed passage, and what is not printed

KG14 does not state a rule for which chunk may learn a list in the supervised run. What it gives:
- each list has its own chunk: "3!(5 choose 3) + 4!(5 choose 4) = 205 different combinations of sequences drawn from five items, up to length 4" (T3 `ca4b444e`). This quote is partial: the extraction lost the 1- and 2-item terms, so the two terms shown sum to 180; the count is 5 + 20 + 60 + 120 = 205, and the general formula in the same passage has all four terms;
- selection between chunks of one length that receive different inputs rests on a chunk receiving all of its inputs: "the Masking Field can also select between list chunks of the same length, but which receive different inputs, so long as the weights to the Masking Field are balanced. For example, if one list chunk receives its bottom-up inputs from the items 1, 2, 3, and 4, and the other from 1, 2, 3, and 5, then when the sequence 1-2-3-4 is presented, the first list chunk will be selected because it receives all of its bottom-up inputs" (`45b31381`, quoted in part: the sentence goes on "which will give it a larger total input because of balanced weights"). It concerns selection between same-length chunks, not which chunk may learn a list, and it is not a training-eligibility rule;
- the reset rule concerns a chunk "previously associated with a different sequence" only (`e085cae0`).

The balanced weights of the structured field give the selection the first passage describes. The per-chunk calibrated start (KG14 eq 8, `70196649`, `99df0a53`) does not give it to every list: an untagged chunk of a bigger set can win a short list, and the reset does not stop it (it holds nothing).

## The change (an RDR-100 departure, engineered)

A list may be learned only by a chunk of its own item set. `IdentityTags(chunks, key)`: with a per-chunk family key (an id of the item set), chunk j is forbidden for the presented list l when `key[j] != key[l]`. `MatchReset.reset()` starts the forbidden chunks with their reset gate at 1,
so their shunting inhibition keeps them from crossing .2 and no search time is spent on them. They are not exactly inactive: eq 12's write and the fast-commit write are scaled by f(c), which is 0 only at c = 0 (`Commitment.learn` skips only f = 0). Measured on a 64-chunk field with fast commit A = 1000 and the key, 24 trials (`IdentityTagsTest`): the largest change of a forbidden chunk's weight in a trial is 6e-8, one float step, against .94 for a chunk that learns. The end-state templates are exact (cosine 1.0000), so no result depends on it; `MatchReset.shut()` does not count them as resets. `SearchLearner` takes the key (`teacher` required) and presents the list's identity before the reset. With no key nothing is forbidden and every trial, digest and test is the earlier one.
The harness builds the key from `Kg14Description.sets()` (`Kg14CapabilityTeacher.setKey`). The rule still leaves the learner the whole order problem: within an item set the teacher's reset chooses among the s! chunks and learning has to leave the lists of one set apart, which is KG14's 1-2-3-4 against 4-3-2-1.
Not tested: whether fast commit is needed with the rule (A = 0 and the set rule were not run), and size-only eligibility. Main code is additive: three files, two new constructors, one loop and one condition; no literals other than 0 and 1.

## Not shown

The rule gives the item set of the list to the learner's search, as the teacher's identity already gives the list. This run shows that with it the instar law at 1,000 times the printed rate, fast commit, the identity reset and the calibrated start (as read from the print) reach the structured field's scores on three seeds, supervised; it does not show that the set restriction is what KG14's network does by itself, and the plain arm without the rule stays at 48 of 205. Not tested: the printed alpha with the rule, A = 0 with the rule, the random start with the rule, and a list with a repeated item.

## Observations

Seed 6, pass 2 had 2 trials with no winner (credit .990 in that pass); the lists were won in the later passes and the end state has 205 committed chunks and no list without one. Seeds 5 and 7 had none.

## Tests

Scratch clone of a39d644 plus these files, `lab-remote -c lab-m`: 114 pass, 0 fail. `IdentityTagsTest` 12 (2 new: the key forbids the chunks outside the list's family; with the item-set key every winner is of the list's item set and with one family the trial and the frozen weights are the unkeyed ones bit for bit), `CorticalStructureTest` 5 (every literal tagged), `Kg14BitIdentityTest` 1, `CommitmentTest` 9, `FastCommitTest` 8, `MatchResetTest` 15, `SearchLearnerTest` 3, `ShapeMatchTest` 9 (the teacher-off digests, unchanged), `Kg14CapabilityLearnedTest` 8, `Kg14CapabilityCalibratedTest` 2, `Kg14CapabilityTest` 11, `Kg14CapabilityStatesTest` 7, `Kg14LearningProtocolTest` 14, `Kg14LearningControlsTest` 10.
